package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;
import java.sql.Timestamp;

@Serdeable
public record DocumentMetadata(String title, Timestamp lastUpdated)
{
}
