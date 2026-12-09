package com.llm.app.service;


import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.Filter;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import io.micronaut.context.annotation.Value;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import com.llm.app.model.DocumentChunk;
import com.llm.app.model.SearchResult;

import java.sql.Timestamp;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Singleton
public class VectorStoreService {

    @Inject
    EmbeddingStore<TextSegment> embeddingStore;

    @Value("${rag.vectorstore.table:document_chunks}")
    private final String tableName;

    @Value("${rag.vectorstore.distance:cosine}")
    private final String distanceMetric;

    @Value("${rag.top-k:5}")
    private final int defaultTopK;


    /**
     *
     * tableName: The pgvector table name where embeddings are stored.
     * Default is document_chunks.
     *
     * distanceMetric: The similarity metric (cosine or L2) for vector search.
     * Default is cosine.
     *
     * defaultTopK: Default number of results to return if not specified.
     * Default is 5.
     *
     *
     * These values are externalized to application.properties so you can
     * change them without recompiling.
     * The syntax ${property.key:default_value} means: read from properties,
     * use the default if not found.
     * */



    @Inject
    public VectorStoreService(
            EmbeddingStore<TextSegment> embeddingStore,
            String tableName,
            String distanceMetric,
            int defaultTopK
    ) {
        this.embeddingStore = embeddingStore;
        this.tableName = tableName;
        this.distanceMetric = distanceMetric;
        this.defaultTopK = defaultTopK;

        /**
         *
         * @Inject tells Micronaut to use this constructor for dependency injection
         * All four dependencies are passed as parameters: EmbeddingStore and the
         * three @Value configuration fields
         *
         * Micronaut will automatically inject the values from @Value annotations
         * into the constructor parameters
         *
         * This ensures the object is fully initialized when created and all fields
         * are immutable (final)
         *
         * Your current constructor manually sets distanceMetric and defaultTopK to
         * hardcoded values, which defeats the purpose of the @Value annotations.
         *
         * The constructor should accept all four values as parameters and assign them.
         *
         *
         * */
    }



    public void store(List<DocumentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return;
        }

        for (DocumentChunk chunk : chunks) {

            try {

                // Step 4a: Create Metadata object
            Metadata metadata = new Metadata();

            // Step 4b: Put all filterable fields into metadata
            metadata.put("docId", chunk.docId());
            metadata.put("department", chunk.department());
            metadata.put("sensitivity", chunk.sensitivity());
            metadata.put("allowedRoles", String.join(",", chunk.allowedRoles()));
            metadata.put("headingPath", chunk.headingPath());
            metadata.put("lastUpdated", chunk.lastUpdated().toString());
            metadata.put("chunkId", chunk.chunkId());
            metadata.put("title", chunk.title());

            // Step 4c: Create TextSegment from chunk text and metadata
            TextSegment textSegment = TextSegment.from(chunk.chunkText(), metadata);

            // Step 4d: Create Embedding from the double[] vector
            float[] floatVector = new float[chunk.embedding().length];
            for (int i = 0; i < chunk.embedding().length; i++) {
                floatVector[i] = (float) chunk.embedding()[i];
            }
            Embedding embedding = new Embedding(floatVector);

            // Step 4e: Store in pgvector
            embeddingStore.add(embedding, textSegment);
            } catch (Exception e) {
                System.err.println("Failed to store chunk " + chunk.chunkId() + ": " + e.getMessage());
                // Continue with next chunk instead of failing entire batch
            }

            /**
             *
             * 4a: Metadata is a LangChain4j key-value map that stores filterable
             * attributes alongside the text
             *
             * 4b: These fields enable permission filtering at query time
             * (docId for citations, sensitivity/allowedRoles for security)
             *
             * 4c: TextSegment wraps text + metadata together as a single unit
             * for storage
             *
             * 4d: Embedding wraps the double[] vector in LangChain4j's type
             *
             * 4e: embeddingStore.add() persists the embedding+segment pair
             * to pgvector
             *
             * */


        }



    }

    public List<SearchResult> search(double[] queryVector, String userRole, int topK) {

        if (queryVector == null || queryVector.length == 0) return List.of();
        if (userRole == null || userRole.trim().isEmpty()) return List.of();


        // Step 5a: Convert queryVector from double[] to float[]
        float[] floatQueryVector = new float[queryVector.length];
        for (int i = 0; i < queryVector.length; i++) {
            floatQueryVector[i] = (float) queryVector[i];
        }

        // Step 5b: Create Embedding from query vector
        Embedding queryEmbedding = new Embedding(floatQueryVector);

        // Step 5c: Build permission filter
        // Filter: allowedRoles contains userRole OR sensitivity = 'public'
        Filter filter = MetadataFilterBuilder.metadataKey("allowedRoles").containsString(userRole)
                .or(MetadataFilterBuilder
                        .metadataKey("sensitivity").isEqualTo("public"));

        try {

            // Step 5d: Execute vector search
        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.search(EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(topK)
                .filter((Filter) filter)
                .build()).matches();
        // Step 5e: Convert results to SearchResult list
        List<SearchResult> results = new ArrayList<>();
        for (EmbeddingMatch<TextSegment> match : matches) {
            TextSegment segment = match.embedded();
            Metadata metadata = segment.metadata();

            // Reconstruct DocumentChunk from metadata
            DocumentChunk chunk = new DocumentChunk(
                    metadata.getString("chunkId"),
                    metadata.getString("docId"),
                    metadata.getString("title"),
                    metadata.getString("department"),
                    metadata.getString("sensitivity"),
                    List.of(metadata.getString("allowedRoles").split(",")),
                    Timestamp.valueOf(metadata.getString("lastUpdated")),
                    metadata.getString("headingPath"),
                    segment.text(),
                    queryVector // This is a placeholder; actual embedding not needed for SearchResult
            );

            // Convert cosine distance to similarity score (1 - distance)
            double semanticScore = 1.0 - match.score();

            results.add(new SearchResult(chunk, semanticScore, 0.0, 0.0));
        }

        return results;
        } catch (Exception e) {
            System.err.println("Vector search failed: " + e.getMessage());
            return List.of(); // Return empty list on failure
        }
    }



}
