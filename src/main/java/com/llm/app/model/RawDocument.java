package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;
import java.sql.Timestamp;

@Serdeable
public record RawDocument(
        String fileName,
        String filePath,
        String content,
        String title,
        String fileType,  // "txt", "md", "pdf", "docx"
    Timestamp lastUpdated  // Add this field

        ) {

}
