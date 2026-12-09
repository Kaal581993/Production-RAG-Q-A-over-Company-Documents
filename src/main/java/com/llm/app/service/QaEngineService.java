package com.llm.app.service;

import com.llm.app.model.Citation;
import com.llm.app.model.QaRequest;
import com.llm.app.model.QaResponse;
import com.llm.app.model.SearchResult;
import dev.langchain4j.model.chat.ChatModel;
import io.micronaut.context.annotation.Value;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Singleton
public class QaEngineService {

    private final ChatModel chatModel;
    private final HybridSearchService hybridSearch;
    private final TracingService tracingService;

    @Inject
    public QaEngineService(ChatModel chatModel, HybridSearchService hybridSearch, TracingService tracingService) {
        this.chatModel = chatModel;
        this.hybridSearch = hybridSearch;
        this.tracingService = tracingService;
    }

    @Value("${rag.top-k:5}")
    private int topK;

    public QaResponse answer(QaRequest request) {

        if (request == null || request.question() == null || request.question().trim().isEmpty())
            return new QaResponse(
                    "Invalid request",
                    request.userRole(),
                    null,
                    List.of(),
                    false,
                    null);

        long startTime = System.currentTimeMillis();

        // Start trace
        String traceId = tracingService.startTrace(request.question(), request.userRole());

        try {
            // Search for relevant chunks
            List<SearchResult> results = hybridSearch.search(request.question(), request.userRole(), topK);

            // Build prompt with context
            String prompt = buildPrompt(request.question(), results);

            // Get LLM answer
            String answer = chatModel.chat(prompt);

            // Extract citations
            List<Citation> citations = extractCitations(answer, results);

            // Check groundedness
            boolean grounded = isGrounded(answer, results);

            // Calculate latency
            long latency = System.currentTimeMillis() - startTime;

            // Finish trace
            tracingService.finishTrace(traceId, answer, citations, latency);

            return new QaResponse(request.question(), request.userRole(), answer, citations, grounded, traceId);

        } catch (Exception e) {
            System.err.println("QA engine failed: " + e.getMessage());
            return new QaResponse(request.question(), request.userRole(),
                    "I don't have enough information to answer that.", List.of(), false, traceId);
        }
    }

    private String buildPrompt(String question, List<SearchResult> results) {
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            context.append("[").append(i + 1).append("] ").append(results.get(i).chunk().chunkText()).append("\n\n");
        }

        return "Answer the following question using ONLY the provided context. " +
                "Cite your sources using [1], [2], etc. " +
                "If the context does not contain enough information, reply exactly: " +
                "'I don't have enough information to answer that.'\n\n" +
                "Context:\n" + context + "\n" +
                "Question: " + question;
    }

    private List<Citation> extractCitations(String answer, List<SearchResult> results) {
        List<Citation> citations = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\[(\\d+)\\]");
        Matcher matcher = pattern.matcher(answer);

        while (matcher.find()) {
            int ref = Integer.parseInt(matcher.group(1));
            if (ref > 0 && ref <= results.size()) {
                SearchResult result = results.get(ref - 1);
                String excerpt = result.chunk().chunkText().substring(0, Math.min(100, result.chunk().chunkText().length()));
                citations.add(new Citation(ref, result.chunk().docId(), result.chunk().title(),
                        result.chunk().chunkId(), excerpt));
            }
        }
        return citations;
    }

    private boolean isGrounded(String answer, List<SearchResult> results) {
        if (results.isEmpty()) return false;
        String lowerAnswer = answer.toLowerCase();
        return !lowerAnswer.contains("i don't have enough information") &&
                !lowerAnswer.contains("cannot answer");
    }
}