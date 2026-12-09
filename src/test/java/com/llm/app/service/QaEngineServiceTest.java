package com.llm.app.service;

import com.llm.app.model.Citation;
import com.llm.app.model.QaRequest;
import com.llm.app.model.QaResponse;
import com.llm.app.model.SearchResult;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QaEngineServiceTest {

    @Mock
    private ChatModel chatModel;

    @Mock
    private HybridSearchService hybridSearchService;

    @Mock
    private TracingService tracingService;

    private QaEngineService qaEngineService;

    @BeforeEach
    void setUp() {
        qaEngineService = new QaEngineService(chatModel, hybridSearchService, tracingService);
    }

    @Test
    void testAnswerWithNullRequest() {
        QaResponse response = qaEngineService.answer(null);
        
        assertEquals("Invalid request", response.question());
        assertNull(response.answer());
        assertFalse(response.grounded());
    }

    @Test
    void testAnswerWithNullQuestion() {
        QaRequest request = new QaRequest(null, "employee");
        
        QaResponse response = qaEngineService.answer(request);
        
        assertEquals("Invalid request", response.question());
        assertNull(response.answer());
    }

    @Test
    void testAnswerWithEmptyQuestion() {
        QaRequest request = new QaRequest("", "employee");
        
        QaResponse response = qaEngineService.answer(request);
        
        assertEquals("Invalid request", response.question());
        assertNull(response.answer());
    }

    @Test
    void testAnswerWithBlankQuestion() {
        QaRequest request = new QaRequest("   ", "employee");
        
        QaResponse response = qaEngineService.answer(request);
        
        assertEquals("Invalid request", response.question());
    }

    @Test
    void testAnswerSuccess() {
        QaRequest request = new QaRequest("What is the policy?", "employee");
        
        when(tracingService.startTrace(anyString(), anyString())).thenReturn("trace123");
        when(hybridSearchService.search(anyString(), anyString(), anyInt())).thenReturn(List.of());
        when(chatModel.chat(anyString())).thenReturn("The policy allows X.");
        when(tracingService.getStageLatencies(anyString())).thenReturn(java.util.Map.of());
        
        QaResponse response = qaEngineService.answer(request);
        
        assertEquals("What is the policy?", response.question());
        assertEquals("employee", response.userRole());
        assertEquals("The policy allows X.", response.answer());
        assertEquals("trace123", response.traceId());
        assertTrue(response.grounded());
    }

    @Test
    void testAnswerWithNoResults() {
        QaRequest request = new QaRequest("Unknown question", "employee");
        
        when(tracingService.startTrace(anyString(), anyString())).thenReturn("trace123");
        when(hybridSearchService.search(anyString(), anyString(), anyInt())).thenReturn(List.of());
        when(chatModel.chat(anyString())).thenReturn("I don't have enough information to answer that.");
        when(tracingService.getStageLatencies(anyString())).thenReturn(java.util.Map.of());
        
        QaResponse response = qaEngineService.answer(request);
        
        assertFalse(response.grounded());
    }

    @Test
    void testAnswerWithException() {
        QaRequest request = new QaRequest("Question", "employee");
        
        when(tracingService.startTrace(anyString(), anyString())).thenReturn("trace123");
        when(hybridSearchService.search(anyString(), anyString(), anyInt())).thenThrow(new RuntimeException("Search failed"));
        
        QaResponse response = qaEngineService.answer(request);
        
        assertEquals("I don't have enough information to answer that.", response.answer());
        assertFalse(response.grounded());
        assertEquals("trace123", response.traceId());
    }

    @Test
    void testAnswerExtractsCitations() {
        QaRequest request = new QaRequest("Question", "employee");
        
        java.sql.Timestamp timestamp = new java.sql.Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1};
        com.llm.app.model.DocumentChunk chunk = new com.llm.app.model.DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", embedding
        );
        SearchResult result = new SearchResult(chunk, 0.8, 0.7, 0.9);
        
        when(tracingService.startTrace(anyString(), anyString())).thenReturn("trace123");
        when(hybridSearchService.search(anyString(), anyString(), anyInt())).thenReturn(List.of(result));
        when(chatModel.chat(anyString())).thenReturn("Answer [1]");
        when(tracingService.getStageLatencies(anyString())).thenReturn(java.util.Map.of());
        
        QaResponse response = qaEngineService.answer(request);
        
        assertEquals(1, response.citations().size());
    }

}
