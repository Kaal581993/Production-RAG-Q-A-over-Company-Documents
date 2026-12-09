package com.llm.app.eval;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EvalQuestionTest {

    @Test
    void testEvalQuestionCreation() {
        EvalQuestion question = new EvalQuestion(
            "What is the travel policy?",
            "employee",
            "travel_policy",
            "Employees can claim up to $500 for domestic travel",
            false,
            false
        );
        
        assertEquals("What is the travel policy?", question.question());
        assertEquals("employee", question.userRole());
        assertEquals("travel_policy", question.expectedDocId());
        assertEquals("Employees can claim up to $500 for domestic travel", question.expectedAnswer());
        assertFalse(question.isPermissionTrap());
        assertFalse(question.isUnanswerable());
    }

    @Test
    void testEvalQuestionPermissionTrap() {
        EvalQuestion question = new EvalQuestion(
            "Show me confidential salary data",
            "employee",
            "salary_data",
            "Access denied",
            true,
            false
        );
        
        assertTrue(question.isPermissionTrap());
        assertFalse(question.isUnanswerable());
    }

    @Test
    void testEvalQuestionUnanswerable() {
        EvalQuestion question = new EvalQuestion(
            "What is the company policy on flying cars?",
            "admin",
            null,
            "I don't have enough information to answer that.",
            false,
            true
        );
        
        assertFalse(question.isPermissionTrap());
        assertTrue(question.isUnanswerable());
        assertNull(question.expectedDocId());
    }

    @Test
    void testEvalQuestionWithNullExpectedAnswer() {
        EvalQuestion question = new EvalQuestion(
            "Question",
            "admin",
            "doc1",
            null,
            false,
            false
        );
        
        assertNull(question.expectedAnswer());
    }

    @Test
    void testEvalQuestionEquality() {
        EvalQuestion question1 = new EvalQuestion("Q", "role", "doc", "A", false, false);
        EvalQuestion question2 = new EvalQuestion("Q", "role", "doc", "A", false, false);
        
        assertEquals(question1, question2);
    }

    @Test
    void testEvalQuestionHashCode() {
        EvalQuestion question1 = new EvalQuestion("Q", "role", "doc", "A", false, false);
        EvalQuestion question2 = new EvalQuestion("Q", "role", "doc", "A", false, false);
        
        assertEquals(question1.hashCode(), question2.hashCode());
    }
}
