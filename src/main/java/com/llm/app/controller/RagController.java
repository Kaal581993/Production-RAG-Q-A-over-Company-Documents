package com.llm.app.controller;

import com.llm.app.model.HealthResponse;
import com.llm.app.model.IngestRequest;
import com.llm.app.model.IngestResponse;
import com.llm.app.model.QaRequest;
import com.llm.app.model.QaResponse;
import com.llm.app.model.TraceResponse;
import com.llm.app.service.BM25Service;
import com.llm.app.service.ChunkingService;
import com.llm.app.service.DocumentLoaderService;
import com.llm.app.service.EmbeddingService;
import com.llm.app.service.QaEngineService;
import com.llm.app.service.TracingService;
import com.llm.app.service.VectorStoreService;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Post;
import jakarta.inject.Inject;
import jakarta.validation.Valid;

import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.List;

@Controller("/api")
public class RagController {

    private final QaEngineService qaEngineService;
    private final DocumentLoaderService documentLoaderService;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;
    private final BM25Service bm25Service;
    private final TracingService tracingService;

    @Inject
    public RagController(
            QaEngineService qaEngineService,
            DocumentLoaderService documentLoaderService,
            ChunkingService chunkingService,
            EmbeddingService embeddingService,
            VectorStoreService vectorStoreService,
            BM25Service bm25Service,
            TracingService tracingService) {
        this.qaEngineService = qaEngineService;
        this.documentLoaderService = documentLoaderService;
        this.chunkingService = chunkingService;
        this.embeddingService = embeddingService;
        this.vectorStoreService = vectorStoreService;
        this.bm25Service = bm25Service;
        this.tracingService = tracingService;
    }

    @Post("/ask")
    public QaResponse ask(@Body @Valid QaRequest request) {
        return qaEngineService.answer(request);
    }

    @Post("/documents")
    public IngestResponse ingest(@Body @Valid IngestRequest request) {
        try {
            // Step 1: Load documents
            var documents = documentLoaderService.loadDocuments(Paths.get(request.folderPath()));

            // Step 2: Chunk all documents
            var allChunks = documents.stream()
                    .flatMap(doc -> chunkingService.chunk(
                            doc,
                            doc.fileName(), // Use fileName as docId
                            request.department(),
                            request.sensitivity(),
                            request.allowedRoles(),
                            doc.lastUpdated()
                    ).stream())
                    .toList();

            // Step 3: Generate embeddings
            var embeddings = embeddingService.embedAll(
                    allChunks.stream().map(chunk -> chunk.chunkText()).toList()
            );

            // Step 4: Combine chunks with embeddings
            for (int i = 0; i < allChunks.size(); i++) {
                var chunk = allChunks.get(i);
                var embedding = embeddings.get(i);
                // Create new chunk with embedding
                var chunkWithEmbedding = new com.llm.app.model.DocumentChunk(
                        chunk.chunkId(),
                        chunk.docId(),
                        chunk.title(),
                        chunk.department(),
                        chunk.sensitivity(),
                        chunk.allowedRoles(),
                        chunk.lastUpdated(),
                        chunk.headingPath(),
                        chunk.chunkText(),
                        embedding
                );
                // Update the chunk in the list (or create new list)
                allChunks.set(i, chunkWithEmbedding);
            }

            // Step 5: Store in vector store
            vectorStoreService.store(allChunks);

            // Step 6: Index in BM25
            bm25Service.index(allChunks);

            return new IngestResponse("success", documents.size(), "Successfully loaded " + documents.size() + " documents");
        } catch (Exception e) {
            return new IngestResponse("error", 0, "Ingestion failed: " + e.getMessage());
        }
    }

    @Get("/health")
    public HealthResponse health() {
        try {
            // Simple health check - if we get here, the service is up
            return new HealthResponse("healthy", "connected", "available");
        } catch (Exception e) {
            return new HealthResponse("unhealthy", "disconnected", "unavailable");
        }
    }

    @Get("/traces/{traceId}")
    public TraceResponse getTrace(@PathVariable String traceId) {
        // TracingService currently doesn't persist traces - return placeholder
        return new TraceResponse(traceId, null, null, null, tracingService.getStageLatencies(traceId), 0);
    }

    @Post("/clear")
    public IngestResponse clear() {
        try {
            // Note: VectorStoreService and BM25Service don't have clear methods yet
            // This is a placeholder for future implementation
            return new IngestResponse("success", 0, "Clear operation not yet implemented");
        } catch (Exception e) {
            return new IngestResponse("error", 0, "Clear failed: " + e.getMessage());
        }
    }
}
