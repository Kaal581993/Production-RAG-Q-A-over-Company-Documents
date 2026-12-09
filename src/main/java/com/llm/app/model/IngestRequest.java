package com.llm.app.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record IngestRequest(
        @NotBlank(message = "folderPath is required") String folderPath,
        @NotBlank(message = "department is required") String department,
        @NotBlank(message = "sensitivity is required") String sensitivity,
        @NotNull(message = "allowedRoles is required") List<String> allowedRoles
) {}
