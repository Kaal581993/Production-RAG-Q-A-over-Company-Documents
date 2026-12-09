package com.llm.app.eval;

public record EvalQuestion(
        String question,
        String userRole,
        String expectedDocId,
        String expectedAnswer,
        boolean isPermissionTrap,
        boolean isUnanswerable
) {
}
