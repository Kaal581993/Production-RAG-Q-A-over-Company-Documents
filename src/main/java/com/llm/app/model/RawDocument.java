package com.llm.app.model;

import java.sql.Timestamp;

public record RawDocument(
        String fileName,
        String filePath,
        String content,
        String title,
        String fileType,  // "txt", "md", "pdf", "docx"
    Timestamp lastUpdated  // Add this field

        ) {

}
