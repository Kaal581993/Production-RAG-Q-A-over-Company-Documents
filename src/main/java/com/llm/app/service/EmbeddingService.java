package com.llm.app.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import io.micronaut.context.annotation.Value;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final String modelName;
    private final int expectedDimension;


    // Why: Read from application.properties with sensible defaults

    @Inject
    public EmbeddingService(
            EmbeddingModel embeddingModel,
            @Value("${rag.embedding.model:mxbai-embed-large}") String modelName,
            @Value("${rag.embedding.dimension:384}") int expectedDimension
    ) {
        this.embeddingModel = embeddingModel;
        this.modelName = modelName;
        this.expectedDimension = expectedDimension;
    }


    private final Map<String, double[]> cache = new ConcurrentHashMap<>();


    public double[] embed(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        // Why: Check cache before making API call
        double[] cached = cache.get(text);
        if (cached != null) {
            return cached;
        }


        try {
            Embedding embedding = embeddingModel.embed(text).content();
            double[] vector = embedding.vectorAsDoubleArray();

            // Why: pgvector requires all vectors in a column to have the same dimension
            if (vector.length != expectedDimension) {
                System.err.println("Dimension mismatch: expected " + expectedDimension +
                        ", got " + vector.length);
                return null;
            }

            /**
             *
             * Why this matters: Different models produce different dimensions (384, 768, 1536).
             * Storing mixed dimensions in pgvector will cause
             * query failures.
             *
             * */
            // Why: Cache successful embeddings for
            // reuse
            cache.put(text, vector);
            /**
             *
             * Why: Caching successful embeddings can
             * improve performance by avoiding redundant
             * API calls and reducing the load on
             * the embedding model.
             * */
            return vector;

        } catch (Exception e) {
            // Why: Log the error but don't crash the entire ingestion pipeline
            // Consider using a logger here

            /**
             *
             * Why this matters: Network failures, rate limits,
             * or model errors shouldn't abort the entire document
             * ingestion. One bad chunk shouldn't stop the rest.
             *
             * */

            System.err.println("Embedding failed for text: " + e.getMessage());
            return null;
        }
    }


    // Why: Batch embedding reduces API
    // calls for large documents
    public List<double[]> embedAll(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return List.of();
        }

        List<double[]> embeddings = new ArrayList<>();

        for (String text : texts) {
            // Why: Preserve list alignment - null
            // in result for null/blank input

            if (text == null || text.isBlank()) {
                embeddings.add(null);
            } else {
                embeddings.add(embed(text));
            }
        }

        return embeddings;
    }
}