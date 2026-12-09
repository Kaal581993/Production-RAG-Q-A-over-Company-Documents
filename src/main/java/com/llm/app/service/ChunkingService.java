package com.llm.app.service;

import com.llm.app.model.DocumentChunk;
import com.llm.app.model.RawDocument;
import jakarta.inject.Singleton;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class ChunkingService {

    public List<DocumentChunk> chunk(RawDocument doc, String docId,
                                     String department, String sensitivity,
                                     List<String> allowedRoles, Timestamp lastUpdated) {

        if (doc == null || doc.content() == null || doc.content().isBlank()) {
            return List.of();
        }

        sensitivity = normalizeSensitivity(sensitivity);
        allowedRoles = normalizeAllowedRoles(allowedRoles);
        String[] lines = doc.content().split("\\R");

        // Why: Encapsulates all mutable state for chunking (Encapsulate What Changes principle)
        ChunkingContext context = new ChunkingContext(this, docId, doc.title(), department, sensitivity, allowedRoles, lastUpdated);
        
        for (String line : lines) {
            processLine(line, context, doc.fileType());
        }
        
        flushFinalChunk(context);
        return context.chunks;
    }

    // Why: Per problem_statement.md, "no declared access rules must default to most restrictive"
    private String normalizeSensitivity(String sensitivity) {
        if (sensitivity == null || sensitivity.isBlank()) {
            return "Restricted";
        }
        return sensitivity;
    }

    // Why: null allowedRoles would break retrieval filters
    private List<String> normalizeAllowedRoles(List<String> allowedRoles) {
        if (allowedRoles == null) {
            return List.of();
        }
        return List.copyOf(allowedRoles); // Make immutable
    }

    private void processLine(String line, ChunkingContext context, String fileType) {
        String trimmed = line.stripLeading();
        
        // Why: Comments like # inside code blocks must not be treated as headings
        if (isCodeBlockFence(trimmed)) {
            context.toggleCodeBlock();
            context.appendLine(line);
            return; // Skip heading detection for this line
        }
        
        // Why: Don't parse headings inside code blocks
        if (context.isInCodeBlock()) {
            context.appendLine(line);
            return;
        }
        
        Integer headingLevel = parseHeadingLevel(trimmed);
        if (headingLevel != null) {
            handleMarkdownHeading(trimmed, headingLevel, context);
        } else if (shouldDetectFallbackHeading(fileType, context)) {
            // Why: For txt/pdf with no # headings, detect numbered sections
            handleFallbackHeading(trimmed, context);
        } else {
            handleBodyLine(trimmed, line, context);
        }
    }

    // Why: Detect fenced code blocks (``` or ~~~) to protect # comments inside
    private boolean isCodeBlockFence(String trimmed) {
        return trimmed.startsWith("```") || trimmed.startsWith("~~~");
    }

    private void handleMarkdownHeading(String trimmed, int level, ChunkingContext context) {
        // Why: Save previous chunk before updating heading
        context.flushChunk();
        // Why: Update heading stack using the parsed headingLevel (safe, no indexOf crash)
        context.updateHeadingStack(level, trimmed.substring(level).trim());
        // Why: Prepend heading to chunk for better BM25 search
        context.prependHeadingToChunk();
    }

    // Why: Only detect fallback headings for txt files with no # headings yet
    private boolean shouldDetectFallbackHeading(String fileType, ChunkingContext context) {
        return fileType.equals("txt") && context.headingStack.isEmpty() && !context.isInCodeBlock();
    }

    private void handleFallbackHeading(String trimmed, ChunkingContext context) {
        // Why: Pattern like "1.2 Section Title" or "SECTION TITLE" for non-Markdown files
        if (isFallbackHeading(trimmed)) {
            context.flushChunk();
            // Why: Treat as level-2 heading
            context.updateHeadingStack(2, trimmed);
            context.prependHeadingToChunk();
        }
    }

    // Why: Detect numbered sections (1.2 Title) or ALL-CAPS headers for non-Markdown
    private boolean isFallbackHeading(String trimmed) {
        return trimmed.matches("^\\d+\\.\\d+\\s+.+") || trimmed.matches("^[A-Z][A-Z\\s]{5,}$");
    }

    private void handleBodyLine(String trimmed, String line, ChunkingContext context) {
        context.appendLine(line);
        
        // Why: Only split at paragraph boundaries, not mid-sentence, target 350+ words
        if (shouldSplitChunk(trimmed, context)) {
            // Why: Flush current chunk with same headingPath
            context.flushChunk();
            // Why: Re-prepend heading for the next chunk
            context.prependHeadingToChunk();
        }
    }

    private boolean shouldSplitChunk(String trimmed, ChunkingContext context) {
        // Why: Never cut a code block in half
        if (context.isInCodeBlock()) return false;
        // Why: Never split mid-table
        if (isTableLine(trimmed)) return false;
        // Why: Only split at paragraph boundaries (blank lines)
        if (!trimmed.isEmpty()) return false;
        // Why: Target 300-500 words, split at 350 as safe midpoint
        return countWords(context.currentChunk.toString()) >= 350;
    }

    // Why: Markdown table rows must never be split mid-table
    private boolean isTableLine(String trimmed) {
        return trimmed.startsWith("|");
    }

    // Why: Don't forget the last chunk after the loop ends
    private void flushFinalChunk(ChunkingContext context) {
        if (!context.currentChunk.toString().isBlank()) {
            context.flushChunk();
        }
    }

    // Why: Build DocumentChunk with all 10 required fields, embedding = null for EmbeddingService
    private DocumentChunk createChunk(ChunkingContext context) {
        String chunkId = context.docId + ":" + context.chunkIndex;
        // Why: Trim to avoid trailing whitespace in chunk text
        String chunkText = context.currentChunk.toString().trim();
        return new DocumentChunk(chunkId, context.docId, context.title, context.department, 
                context.sensitivity, context.allowedRoles, context.lastUpdated, 
                context.currentHeadingPath, chunkText, null);
    }

    // Why: Count whitespace-separated tokens to enforce 300-500 word target
    private int countWords(String text) {
        if (text == null || text.isBlank()) return 0;
        return text.trim().split("\\s+").length;
    }

    // Why: Safe heading parser that won't crash on #NoSpace or # alone
    private Integer parseHeadingLevel(String trimmedLine) {
        // Count consecutive # characters (max 6)
        int level = 0;
        while (level < trimmedLine.length() && level < 6 && trimmedLine.charAt(level) == '#') {
            level++;
        }
        // Must have 1-6 # characters
        if (level < 1 || level > 6) return null;
        // Must have space or tab after the #s
        if (trimmedLine.length() <= level || !Character.isWhitespace(trimmedLine.charAt(level))) return null;
        // Must have non-empty heading text after trimming
        String headingText = trimmedLine.substring(level).trim();
        if (headingText.isEmpty()) return null;
        return level;
    }

    // Why: Encapsulates all mutable state for chunking (Encapsulate What Changes principle)
    private static class ChunkingContext {
        final ChunkingService service;
        final String docId;
        final String title;
        final String department;
        final String sensitivity;
        final List<String> allowedRoles;
        final Timestamp lastUpdated;
        
        List<DocumentChunk> chunks = new ArrayList<>();
        List<String> headingStack = new ArrayList<>();
        StringBuilder currentChunk = new StringBuilder();
        String currentHeadingPath = "";
        int chunkIndex = 0;
        boolean inCodeBlock = false;

        ChunkingContext(ChunkingService service, String docId, String title, String department, String sensitivity,
                       List<String> allowedRoles, Timestamp lastUpdated) {
            this.service = service;
            this.docId = docId;
            this.title = title;
            this.department = department;
            this.sensitivity = sensitivity;
            this.allowedRoles = allowedRoles;
            this.lastUpdated = lastUpdated;
        }

        void toggleCodeBlock() {
            inCodeBlock = !inCodeBlock;
        }

        boolean isInCodeBlock() {
            return inCodeBlock;
        }

        void appendLine(String line) {
            currentChunk.append(line).append("\n");
        }

        // Why: Centralized chunk flushing (DRY principle)
        void flushChunk() {
            if (!currentChunk.toString().isBlank()) {
                chunks.add(service.createChunk(this));
                currentChunk.setLength(0);
                chunkIndex++;
            }
        }

        // Why: Centralized heading stack update (DRY principle)
        void updateHeadingStack(int level, String headingText) {
            // Why: Pop deeper or equal headings safely (no IndexOutOfBoundsException)
            while (headingStack.size() >= level && !headingStack.isEmpty()) {
                headingStack.remove(headingStack.size() - 1);
            }
            headingStack.add(headingText);
            // Why: Create breadcrumb path like "Travel Policy > Meals > Domestic"
            currentHeadingPath = String.join(" > ", headingStack);
        }

        // Why: Prepend heading for better BM25 keyword search on heading terms
        void prependHeadingToChunk() {
            currentChunk.append(currentHeadingPath).append("\n\n");
        }
    }
}
