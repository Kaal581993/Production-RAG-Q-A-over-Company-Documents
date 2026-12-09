package com.llm.app.service;


import com.llm.app.model.DocumentChunk;
import io.micronaut.context.annotation.Value;
import jakarta.inject.Singleton;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.similarities.BM25Similarity;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.RAMDirectory;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.index.Term;
import com.llm.app.model.SearchResult;

import java.sql.Timestamp;
import java.util.ArrayList;

import java.util.List;


@Singleton
public class BM25Service {

    private final Directory indexDirectory;
    private final IndexWriter indexWriter;
    private IndexSearcher indexSearcher;

    @Value("${rag.bm25.k1:1.2}")
    private  float k1;

    @Value("${rag.bm25.b:0.75}")
    private  float b;

    @Value("${rag.top-k:5}")
    private int defaultTopK;

    public BM25Service() {
        try {
            this.indexDirectory = new RAMDirectory();
            IndexWriterConfig config = new IndexWriterConfig(new StandardAnalyzer());
            config.setSimilarity(new BM25Similarity(k1, b));
            this.indexWriter = new IndexWriter(indexDirectory, config);
            this.indexSearcher = new IndexSearcher(DirectoryReader.open(indexWriter));
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize BM25 index", e);
        }
    }


    public void index(List<DocumentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return;
        }

        try {
            for (DocumentChunk chunk : chunks) {
                Document doc = new Document();

                // Stored fields (not indexed, used for reconstruction)
                doc.add(new StringField("chunkId", chunk.chunkId(), Field.Store.YES));
                doc.add(new StringField("docId", chunk.docId(), Field.Store.YES));
                doc.add(new StringField("title", chunk.title(), Field.Store.YES));
                doc.add(new StringField("department", chunk.department(), Field.Store.YES));
                doc.add(new StringField("sensitivity", chunk.sensitivity(), Field.Store.YES));
                doc.add(new StringField("allowedRoles", String.join(",", chunk.allowedRoles()), Field.Store.YES));
                doc.add(new StringField("headingPath", chunk.headingPath(), Field.Store.YES));
                doc.add(new StringField("lastUpdated", chunk.lastUpdated().toString(), Field.Store.YES));

                // Indexed field (tokenized for BM25 search)
                doc.add(new TextField("chunkText", chunk.chunkText(), Field.Store.YES));

                indexWriter.addDocument(doc);
            }

            indexWriter.commit();
            // Reopen searcher to see new documents
            indexSearcher = new IndexSearcher(DirectoryReader.open(indexWriter));

        } catch (Exception e) {
            System.err.println("Failed to index chunks: " + e.getMessage());
        }
    }

    public List<SearchResult> search(String query, String userRole, int topK) {
        if (query == null || query.trim().isEmpty()) return List.of();
        if (userRole == null || userRole.trim().isEmpty()) return List.of();


        try {
            // Parse BM25 query
            QueryParser parser = new QueryParser("chunkText", new StandardAnalyzer());
            Query bm25Query = parser.parse(query);

            // Build permission filter: allowedRoles contains userRole OR sensitivity = 'public'
            BooleanQuery.Builder permissionFilter = new BooleanQuery.Builder();
            permissionFilter.add(new TermQuery(new Term("allowedRoles", userRole)), BooleanClause.Occur.SHOULD);
            permissionFilter.add(new TermQuery(new Term("sensitivity", "public")), BooleanClause.Occur.SHOULD);

            // Combine BM25 query with permission filter
            BooleanQuery.Builder combinedQuery = new BooleanQuery.Builder();
            combinedQuery.add(bm25Query, BooleanClause.Occur.MUST);
            combinedQuery.add(permissionFilter.build(), BooleanClause.Occur.FILTER);

            // Execute search
            TopDocs topDocs = indexSearcher.search(combinedQuery.build(), topK);

            // Convert to SearchResult list
            List<SearchResult> results = new ArrayList<>();
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document doc = indexSearcher.doc(scoreDoc.doc);

                // Reconstruct DocumentChunk from stored fields
                DocumentChunk chunk = new DocumentChunk(
                        doc.get("chunkId"),
                        doc.get("docId"),
                        doc.get("title"),
                        doc.get("department"),
                        doc.get("sensitivity"),
                        List.of(doc.get("allowedRoles").split(",")),
                        // Replace null with actual value
                        Timestamp.valueOf(doc.get("lastUpdated")), // lastUpdated - not stored in Lucene, can add if needed
                        doc.get("headingPath"),
                        doc.get("chunkText"),
                        null // embedding - not needed for keyword search
                );

                results.add(new SearchResult(chunk, 0.0, scoreDoc.score, 0.0));
            }

            return results;

        } catch (Exception e) {
            System.err.println("BM25 search failed: " + e.getMessage());
            return List.of();
        }
    }
}
