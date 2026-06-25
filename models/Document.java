package models;

import java.io.File;

public class Document implements Comparable<Document> {
    public int documentId;
    public String title;
    public String author;
    public String category;
    public long creationTimestamp;
    public int accessFrequency;
    public int fileSizeKB;
    public String filePath;

    public Document(int documentId, String title, String author, String category,
                    long creationTimestamp, int accessFrequency, int fileSizeKB) {
        this(documentId, title, author, category, creationTimestamp, accessFrequency, fileSizeKB, null);
    }

    public Document(int documentId, String title, String author, String category,
                    long creationTimestamp, int accessFrequency, int fileSizeKB, String filePath) {
        this.documentId = documentId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.creationTimestamp = creationTimestamp;
        this.accessFrequency = accessFrequency;
        this.fileSizeKB = fileSizeKB;
        this.filePath = filePath;
    }

    @Override
    public int compareTo(Document other) {
        return Integer.compare(this.documentId, other.documentId);
    }

    @Override
    public String toString() {
        String s = String.format("[%d] %s | %s | %s | Freq: %d | Size: %dKB",
                documentId, title, author, category, accessFrequency, fileSizeKB);
        if (filePath != null) s += " | Path: " + filePath;
        return s;
    }
}
