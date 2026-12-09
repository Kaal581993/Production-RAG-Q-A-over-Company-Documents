package com.llm.app.service;

import com.llm.app.exception.DocumentLoadException;
import com.llm.app.exception.ValidationException;
import com.llm.app.model.DocumentMetadata;
import com.llm.app.model.RawDocument;
import jakarta.inject.Singleton;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.*;

@Singleton
public class DocumentLoaderService {



    public List<RawDocument> loadDocuments(Path folder) {
        if (folder == null) {
            throw new ValidationException("Folder path cannot be null");
        }
        if (!Files.exists(folder)) {
            throw new ValidationException("Folder does not exist: " + folder);
        }
        if (!Files.isDirectory(folder)) {
            throw new ValidationException("Path is not a directory: " + folder);
        }
        if (!Files.isReadable(folder)) {
            throw new ValidationException("Folder is not readable: " + folder);
        }

        List<RawDocument> documents = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(folder)) {
            paths.filter(Files::isRegularFile)
                    .forEach(filePath -> {
                        String fileName = filePath.getFileName().toString();
                        String fileType = getFileType(fileName);

                        if ("txt".equals(fileType) || "md".equals(fileType) || "pdf".equals(fileType) || "docx".equals(fileType)) {
                            try {
                                String content = switch (fileType) {
                                    case "pdf" -> extractPdfText(filePath);
                                    case "docx" -> extractDocxText(filePath);
                                    default -> Files.readString(filePath);
                                };

                                // Extract metadata
                                DocumentMetadata metadata = extractMetadata(filePath, fileType);

                                documents.add(new RawDocument(
                                        fileName,
                                        filePath.toString(),
                                        content,
                                        metadata.title(),
                                        fileType,
                                        metadata.lastUpdated()
                                ));
                            } catch (DocumentLoadException e) {
                                System.err.println("Failed to load " + fileName + ": " + e.getMessage());
                            } catch (IOException e) {
                                System.err.println("Failed to read " + fileName + ": " + e.getMessage());
                                // Skip this file, continue with others
                            }
                        }
                    });
        } catch (Exception e) {
            // log error
        }
        return documents;
    }

    private String extractPdfText(Path filePath) throws DocumentLoadException {
        if (filePath == null) {
            throw new DocumentLoadException("File path cannot be null");
        }
        try (PDDocument document = PDDocument.load(filePath.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            throw new DocumentLoadException("Failed to extract text from PDF: " + filePath, e);
        }
    }

    private String extractDocxText(Path filePath) throws DocumentLoadException {


        if (filePath == null) {
            throw new DocumentLoadException("File path cannot be null");
        }
        StringBuilder content = new StringBuilder();
        try (FileInputStream fis = new FileInputStream(filePath.toFile());
             XWPFDocument document = new XWPFDocument(fis)) {

            for (XWPFParagraph paragraph : document.getParagraphs()) {


                String style = paragraph.getStyle();
                if (style != null && style.startsWith("Heading")) {
                    int level = extractLevelFromStyle(style); // "Heading 1" → 1
                    String markdownHeading = "#".repeat(level) + " " + paragraph.getText();
                    content.append(markdownHeading).append("\n");
                } else {
                    content.append(paragraph.getText()).append("\n");
                }
            }
        } catch (IOException e) {
            throw new DocumentLoadException("Failed to extract text from DOCX: " + filePath, e);
        }
        return content.toString();
    }

    private int extractLevelFromStyle(String style) {
        // style is like "Heading 1", "Heading 2", "Heading 3"
        // Extract the number after the space
        try {
            String[] parts = style.split(" ");
            if (parts.length >= 2) {
                return Integer.parseInt(parts[1]);
            }
        } catch (NumberFormatException e) {
            // If parsing fails, default to level 1
        }
        return 1;
    }

    private DocumentMetadata extractMetadata(Path filePath, String fileType) throws DocumentLoadException {
        String title = null;
        Timestamp lastUpdated = null;

        try {
            // Fallback: file modification time
            lastUpdated = new Timestamp(Files.getLastModifiedTime(filePath).toMillis());
        } catch (IOException e) {
            lastUpdated = new Timestamp(System.currentTimeMillis()); // Use current time as fallback
        }

        switch (fileType) {
            case "pdf":
                title = extractPdfTitle(filePath);
                break;
            case "docx":
                title = extractDocxTitle(filePath);
                break;
            default:
                // For txt/md, use filename without extension as title (current behavior)
                String fileName = filePath.getFileName().toString();
                title = fileName.substring(0, fileName.lastIndexOf('.'));
        }

        return new DocumentMetadata(title, lastUpdated);
    }

    private String extractPdfTitle(Path filePath) throws DocumentLoadException {
        try (PDDocument document = PDDocument.load(filePath.toFile())) {
            PDDocumentInformation info = document.getDocumentInformation();
            String title = info.getTitle();
            if (title != null && !title.isBlank()) {
                return title;
            }
        } catch (IOException e) {
            // Fall through to filename
            System.out.println("Failed to extract title from PDF: " + e.getMessage());
        }
        // Fallback to filename
        String fileName = filePath.getFileName().toString();
        return fileName.substring(0, fileName.lastIndexOf('.'));
    }


    private String extractDocxTitle(Path filePath) throws DocumentLoadException {
        try (FileInputStream fis = new FileInputStream(filePath.toFile());
             XWPFDocument document = new XWPFDocument(fis)) {

            String title = document.getProperties().getCoreProperties().getTitle();
            if (title != null && !title.isBlank()) {
                return title;
            }
        } catch (IOException e) {
            // Fall through to filename
        }
        // Fallback to filename
        String fileName = filePath.getFileName().toString();
        return fileName.substring(0, fileName.lastIndexOf('.'));
    }



    private String getFileType(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(dot + 1).toLowerCase() : "";
    }
}
