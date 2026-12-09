package com.llm.app.controller;

import com.llm.app.model.*;
import com.llm.app.service.*;
import io.micronaut.test.annotation.MockBean;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.List;
import jakarta.inject.Inject;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@MicronautTest
@ExtendWith(MockitoExtension.class)
class RagControllerTest {

    @Inject
    private RagController ragController;

    @MockBean(QaEngineService.class)
    QaEngineService qaEngineService = mock(QaEngineService.class);

    @MockBean(TracingService.class)
    TracingService tracingService = mock(TracingService.class);

    @MockBean(DocumentLoaderService.class)
    DocumentLoaderService documentLoaderService = mock(DocumentLoaderService.class);

    @MockBean(ChunkingService.class)
    ChunkingService chunkingService = mock(ChunkingService.class);

    @MockBean(EmbeddingService.class)
    EmbeddingService embeddingService = mock(EmbeddingService.class);

    @MockBean(VectorStoreService.class)
    VectorStoreService vectorStoreService = mock(VectorStoreService.class);

    @MockBean(BM25Service.class)
    BM25Service bm25Service = mock(BM25Service.class);

    @Test
    void testAskSuccess() {
        QaRequest request = new QaRequest("What is the policy?", "employee");
        QaResponse expectedResponse = new QaResponse(
            "What is the policy?",
            "employee",
            "The policy allows X",
            List.of(),
            true,
            "trace123"
        );
        
        when(qaEngineService.answer(any(QaRequest.class))).thenReturn(expectedResponse);
        
        QaResponse response = ragController.ask(request);
        
        assertEquals(expectedResponse.question(), response.question());
        assertEquals(expectedResponse.answer(), response.answer());
        verify(qaEngineService, times(1)).answer(request);
    }

    @Test
    void testAskWithNullRequest() {
        QaResponse expectedResponse = new QaResponse(
            "Invalid request",
            null,
            null,
            List.of(),
            false,
            null
        );
        
        when(qaEngineService.answer(any())).thenReturn(expectedResponse);
        
        QaResponse response = ragController.ask(null);
        
        assertEquals("Invalid request", response.question());
    }

    @Test
    void testHealthSuccess() {
        HealthResponse response = ragController.health();
        
        assertEquals("healthy", response.status());
        assertEquals("connected", response.database());
        assertEquals("available", response.embeddingModel());
    }

    @Test
    void testGetTrace() {
        String traceId = "trace123";
        when(tracingService.getStageLatencies(traceId)).thenReturn(java.util.Map.of("search", 100L));
        
        TraceResponse response = ragController.getTrace(traceId);
        
        assertEquals(traceId, response.traceId());
        assertEquals(100L, response.stageLatencies().get("search"));
        assertEquals(0L, response.totalLatency());
    }

    @Test
    void testGetTraceWithNullTraceId() {
        when(tracingService.getStageLatencies(any())).thenReturn(java.util.Map.of());
        
        TraceResponse response = ragController.getTrace(null);
        
        assertNull(response.traceId());
    }

    @Test
    void testIngestSuccess() throws Exception {
        IngestRequest request = new IngestRequest(
            "/fake/path",
            "HR",
            "Internal",
            List.of("admin", "hr")
        );
        
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        RawDocument doc = new RawDocument("file.txt", "/path", "Content", "Title", "txt", timestamp);
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", new double[]{0.1}
        );
        
        when(documentLoaderService.loadDocuments(any(Path.class))).thenReturn(List.of(doc));
        when(chunkingService.chunk(any(), any(), any(), any(), any(), any())).thenReturn(List.of(chunk));
        when(embeddingService.embedAll(any())).thenReturn(List.of(new double[]{0.1}));
        doNothing().when(vectorStoreService).store(any());
        doNothing().when(bm25Service).index(any());
        
        IngestResponse response = ragController.ingest(request);
        
        assertEquals("success", response.status());
        assertEquals(1, response.documentsLoaded());
        assertTrue(response.message().contains("Successfully loaded"));
    }

    @Test
    void testIngestWithException() throws Exception {
        IngestRequest request = new IngestRequest(
            "/invalid/path",
            "HR",
            "Internal",
            List.of("admin")
        );
        
        when(documentLoaderService.loadDocuments(any(Path.class)))
            .thenThrow(new com.llm.app.exception.ValidationException("Invalid path"));
        
        IngestResponse response = ragController.ingest(request);
        
        assertEquals("error", response.status());
        assertEquals(0, response.documentsLoaded());
        assertTrue(response.message().contains("Ingestion failed"));
    }

    @Test
    void testClear() {
        IngestResponse response = ragController.clear();
        
        assertEquals("success", response.status());
        assertEquals(0, response.documentsLoaded());
        assertTrue(response.message().contains("not yet implemented"));
    }
}
