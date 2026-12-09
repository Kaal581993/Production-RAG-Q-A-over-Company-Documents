package com.llm.app.service;


import com.llm.app.model.DocumentChunk;
import io.micronaut.context.annotation.Value;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import com.llm.app.model.SearchResult;

import java.util.*;

@Singleton
public class HybridSearchService {

    private final VectorStoreService vectorStore;
    private final BM25Service bm25;

    @Value("${rag.top-k:5}")
    private int topK;

    @Value("${rag.rrf-k:60}")
    private int rrfK;

    private final EmbeddingService embeddingService;

    @Inject
    public HybridSearchService(VectorStoreService vectorStore,
                               BM25Service bm25,
                               EmbeddingService embeddingService) {
        this.vectorStore = vectorStore;
        this.bm25 = bm25;
        this.embeddingService = embeddingService;
    }

    public List<SearchResult> search(String query, String userRole, int k) {

        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        if (userRole == null || userRole.trim().isEmpty()) {
            return List.of();
        }

        try {
            // Step 1: Embed the query for semantic search
            double[] queryVector = embeddingService.embed(query);
            if (queryVector == null) {
                return List.of();
            }

            // Step 2: Get more results from both services (N > k for better fusion)
            int N = Math.max(k * 3, 20);

            List<SearchResult> semanticResults = vectorStore.search(queryVector, userRole, N);
            List<SearchResult> keywordResults = bm25.search(query, userRole, N);

            // Step 3: Build rank maps (chunkId -> rank position, 1-based)
            Map<String, Integer> semanticRanks = new HashMap<>();
            for (int i = 0; i < semanticResults.size(); i++) {
                semanticRanks.put(semanticResults.get(i).chunk().chunkId(), i + 1);
            }

            Map<String, Integer> keywordRanks = new HashMap<>();
            for (int i = 0; i < keywordResults.size(); i++) {
                keywordRanks.put(keywordResults.get(i).chunk().chunkId(), i + 1);
            }

            // Step 4: Collect all unique chunk IDs
            Set<String> allChunkIds = new HashSet<>(semanticRanks.keySet());
            allChunkIds.addAll(keywordRanks.keySet());

            // Step 5: Compute RRF scores for each chunk
            List<SearchResult> fusedResults = new ArrayList<>();
            for (String chunkId : allChunkIds) {
                double rrfScore = 0.0;
                double semanticScore = 0.0;
                double keywordScore = 0.0;
                DocumentChunk chunk = null;

                if (semanticRanks.containsKey(chunkId)) {
                    rrfScore += 1.0 / (rrfK + semanticRanks.get(chunkId));
                    semanticScore = semanticResults.get(semanticRanks.get(chunkId) - 1).semanticScore();
                    chunk = semanticResults.get(semanticRanks.get(chunkId) - 1).chunk();
                }

                if (keywordRanks.containsKey(chunkId)) {
                    rrfScore += 1.0 / (rrfK + keywordRanks.get(chunkId));
                    keywordScore = keywordResults.get(keywordRanks.get(chunkId) - 1).keywordScore();
                    if (chunk == null) {
                        chunk = keywordResults.get(keywordRanks.get(chunkId) - 1).chunk();
                    }
                }

                if (chunk != null) {
                    fusedResults.add(new SearchResult(chunk, semanticScore, keywordScore, rrfScore));
                }
            }

            // Step 6: Sort by fused score descending and return top-K
            fusedResults.sort((a, b) -> Double.compare(b.fusedScore(), a.fusedScore()));
            return fusedResults.stream().limit(k).toList();

        } catch (Exception e) {
            System.err.println("Hybrid search failed: " + e.getMessage());
            return List.of();
        }

        /**
         *
         * Embed query for vector search
         * Fetch N results (more than K) for better fusion
         * Build rank maps for RRF calculation
         * RRF formula: 1/(k + rank_semantic) + 1/(k + rank_keyword)
         * Chunks in both lists get boosted scores
         * Sort by fused score and return top-K
         *
         * **/
    }

}
