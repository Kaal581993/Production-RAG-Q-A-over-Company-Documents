package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;
import java.sql.Timestamp;
import java.util.List;

@Serdeable
public record DocumentChunk(
        String chunkId,        // unique id like "hr_travel_policy:4"
        String docId,          // stable identifier for citations
        String title,          // human-readable source name
        String department,     // Finance, HR, Engineering, Legal, IT
        String sensitivity,    // Public, Internal, Confidential, Restricted
        List<String> allowedRoles, // roles that may read this chunk
        Timestamp lastUpdated, // document date
        String headingPath,    // e.g., "Travel Policy > Meals"
        String chunkText,      // the actual text content
        double[] embedding     // vector embedding
){}