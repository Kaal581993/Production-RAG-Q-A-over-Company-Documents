package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;

class RawDocumentTest {

    @Test
    void testRawDocumentCreation() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        RawDocument document = new RawDocument(
            "document.txt",
            "/path/to/document.txt",
            "This is the content of the document.",
            "Document Title",
            "txt",
            timestamp
        );
        
        assertEquals("document.txt", document.fileName());
        assertEquals("/path/to/document.txt", document.filePath());
        assertEquals("This is the content of the document.", document.content());
        assertEquals("Document Title", document.title());
        assertEquals("txt", document.fileType());
        assertEquals(timestamp, document.lastUpdated());
    }

    @Test
    void testRawDocumentWithPdfType() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        RawDocument document = new RawDocument(
            "report.pdf",
            "/path/report.pdf",
            "PDF content",
            "Report",
            "pdf",
            timestamp
        );
        
        assertEquals("pdf", document.fileType());
    }

    @Test
    void testRawDocumentWithDocxType() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        RawDocument document = new RawDocument(
            "contract.docx",
            "/path/contract.docx",
            "DOCX content",
            "Contract",
            "docx",
            timestamp
        );
        
        assertEquals("docx", document.fileType());
    }

    @Test
    void testRawDocumentWithMarkdownType() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        RawDocument document = new RawDocument(
            "readme.md",
            "/path/readme.md",
            "# Markdown content",
            "README",
            "md",
            timestamp
        );
        
        assertEquals("md", document.fileType());
    }

    @Test
    void testRawDocumentWithEmptyContent() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        RawDocument document = new RawDocument(
            "empty.txt",
            "/path/empty.txt",
            "",
            "Empty",
            "txt",
            timestamp
        );
        
        assertEquals("", document.content());
    }

    @Test
    void testRawDocumentEquality() {
        Timestamp timestamp = new Timestamp(1000L);
        RawDocument doc1 = new RawDocument("file.txt", "/path", "content", "Title", "txt", timestamp);
        RawDocument doc2 = new RawDocument("file.txt", "/path", "content", "Title", "txt", timestamp);
        
        assertEquals(doc1, doc2);
    }

    @Test
    void testRawDocumentHashCode() {
        Timestamp timestamp = new Timestamp(1000L);
        RawDocument doc1 = new RawDocument("file.txt", "/path", "content", "Title", "txt", timestamp);
        RawDocument doc2 = new RawDocument("file.txt", "/path", "content", "Title", "txt", timestamp);
        
        assertEquals(doc1.hashCode(), doc2.hashCode());
    }
}
