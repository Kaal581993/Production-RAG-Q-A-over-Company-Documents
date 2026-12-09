package com.llm.app.service;

import com.llm.app.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DocumentLoaderServiceTest {

    private DocumentLoaderService documentLoaderService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        documentLoaderService = new DocumentLoaderService();
    }

    @Test
    void testLoadDocumentsWithNullPath() {
        assertThrows(ValidationException.class, () -> {
            documentLoaderService.loadDocuments(null);
        });
    }

    @Test
    void testLoadDocumentsWithNonExistentPath() {
        assertThrows(ValidationException.class, () -> {
            documentLoaderService.loadDocuments(Path.of("/non/existent/path"));
        });
    }

    @Test
    void testLoadDocumentsWithFileInsteadOfDirectory() throws Exception {
        Path file = tempDir.resolve("test.txt");
        java.nio.file.Files.writeString(file, "content");
        
        assertThrows(ValidationException.class, () -> {
            documentLoaderService.loadDocuments(file);
        });
    }

    @Test
    void testLoadDocumentsWithEmptyDirectory() {
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertTrue(documents.isEmpty());
    }

    @Test
    void testLoadDocumentsWithTxtFile() throws Exception {
        Path file = tempDir.resolve("test.txt");
        java.nio.file.Files.writeString(file, "This is test content");
        
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertEquals(1, documents.size());
        assertEquals("test.txt", documents.get(0).fileName());
        assertEquals("txt", documents.get(0).fileType());
        assertEquals("This is test content", documents.get(0).content());
    }

    @Test
    void testLoadDocumentsWithMdFile() throws Exception {
        Path file = tempDir.resolve("readme.md");
        java.nio.file.Files.writeString(file, "# Markdown Content");
        
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertEquals(1, documents.size());
        assertEquals("readme.md", documents.get(0).fileName());
        assertEquals("md", documents.get(0).fileType());
    }

    @Test
    void testLoadDocumentsWithMultipleFiles() throws Exception {
        java.nio.file.Files.writeString(tempDir.resolve("file1.txt"), "Content 1");
        java.nio.file.Files.writeString(tempDir.resolve("file2.txt"), "Content 2");
        java.nio.file.Files.writeString(tempDir.resolve("readme.md"), "# README");
        
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertEquals(3, documents.size());
    }

    @Test
    void testLoadDocumentsIgnoresUnsupportedFileTypes() throws Exception {
        java.nio.file.Files.writeString(tempDir.resolve("test.txt"), "Content");
        java.nio.file.Files.writeString(tempDir.resolve("image.png"), "fake image");
        java.nio.file.Files.writeString(tempDir.resolve("data.json"), "{}");
        
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertEquals(1, documents.size());
        assertEquals("test.txt", documents.get(0).fileName());
    }

    @Test
    void testLoadDocumentsSetsTitleFromFilename() throws Exception {
        Path file = tempDir.resolve("my_document.txt");
        java.nio.file.Files.writeString(file, "Content");
        
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertEquals("my_document", documents.get(0).title());
    }

    @Test
    void testLoadDocumentsSetsLastUpdated() throws Exception {
        Path file = tempDir.resolve("test.txt");
        java.nio.file.Files.writeString(file, "Content");
        
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertNotNull(documents.get(0).lastUpdated());
    }

    @Test
    void testLoadDocumentsWithSubdirectory() throws Exception {
        Path subdir = tempDir.resolve("subdir");
        java.nio.file.Files.createDirectories(subdir);
        java.nio.file.Files.writeString(subdir.resolve("nested.txt"), "Nested content");
        java.nio.file.Files.writeString(tempDir.resolve("root.txt"), "Root content");
        
        List<com.llm.app.model.RawDocument> documents = documentLoaderService.loadDocuments(tempDir);
        
        assertEquals(2, documents.size());
    }

}
