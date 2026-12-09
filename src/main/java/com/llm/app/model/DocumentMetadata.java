package com.llm.app.model;

import java.sql.Timestamp;

public record DocumentMetadata(String title, Timestamp lastUpdated)
{
}
