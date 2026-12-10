package com.llm.app.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

@Introspected
@Serdeable
public record QaRequest(
        @NotBlank(message = "question is required") String question,
        @NotBlank(message = "user_role is required") String userRole
)
{}