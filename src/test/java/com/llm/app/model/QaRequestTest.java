package com.llm.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QaRequestTest {

    @Test
    void testQaRequestCreation() {
        QaRequest request = new QaRequest("What is the travel policy?", "employee");
        
        assertEquals("What is the travel policy?", request.question());
        assertEquals("employee", request.userRole());
    }

    @Test
    void testQaRequestWithAdminRole() {
        QaRequest request = new QaRequest("Show me confidential data", "admin");
        
        assertEquals("admin", request.userRole());
    }

    @Test
    void testQaRequestWithEmptyQuestion() {
        QaRequest request = new QaRequest("", "employee");
        
        assertEquals("", request.question());
    }

    @Test
    void testQaRequestWithLongQuestion() {
        String longQuestion = "What is the travel policy for domestic flights? " +
                             "What about international flights? " +
                             "What are the meal allowances?";
        QaRequest request = new QaRequest(longQuestion, "manager");
        
        assertEquals(longQuestion, request.question());
    }

    @Test
    void testQaRequestEquality() {
        QaRequest request1 = new QaRequest("Question", "admin");
        QaRequest request2 = new QaRequest("Question", "admin");
        
        assertEquals(request1, request2);
    }

    @Test
    void testQaRequestHashCode() {
        QaRequest request1 = new QaRequest("Question", "admin");
        QaRequest request2 = new QaRequest("Question", "admin");
        
        assertEquals(request1.hashCode(), request2.hashCode());
    }
}
