package com.llm.app.model;

import jakarta.validation.constraints.NotBlank;

public record QaRequest(
        @NotBlank(message = "question is required") String question,
        @NotBlank(message = "user_role is required") String userRole
)
{}