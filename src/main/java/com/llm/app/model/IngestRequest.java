package com.llm.app.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Introspected
@Serdeable
public record IngestRequest(
        @NotBlank(message = "folderPath is required") String folderPath,
        @NotBlank(message = "department is required") String department,
        @NotBlank(message = "sensitivity is required") String sensitivity,
        @NotNull(message = "allowedRoles is required") List<String> allowedRoles
) {}
