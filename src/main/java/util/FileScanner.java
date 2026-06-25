package util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import models.Document;

public class FileScanner {
    private List<Document> importedDocs;
    private int nextId;

    public FileScanner() {
        importedDocs = new ArrayList<>();
        nextId = 1;
    }

    // O(n) – scan file or directory recursively, add all files as Documents
    public List<Document> scanDirectory(String path) {
        File f = new File(path);
        if (!f.exists()) {
            System.out.println("Path not found: " + path);
            return importedDocs;
        }
        System.out.println("Scanning: " + f.getAbsolutePath());
        int before = importedDocs.size();
        if (f.isDirectory()) {
            scanRecursive(f);
        } else {
            addFile(f);
        }
        int count = importedDocs.size() - before;
        System.out.println("Imported " + count + " documents.");
        return importedDocs;
    }

    private void scanRecursive(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                scanRecursive(f);
            } else if (f.isFile()) {
                addFile(f);
            }
        }
    }

    private void addFile(File f) {
        String name = f.getName();
        String title = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "unknown";
        importedDocs.add(new Document(
            nextId++,
            title,
            "Imported",
            ext,
            f.lastModified(),
            0,
            (int) (f.length() / 1024) + 1,
            f.getAbsolutePath()
        ));
    }

    // O(n) – list imported documents
    public void listAll() {
        if (importedDocs.isEmpty()) {
            System.out.println("No imported documents.");
            return;
        }
        System.out.println("Imported Documents (" + importedDocs.size() + " total):");
        for (Document d : importedDocs) {
            System.out.println("  " + d);
        }
    }

    // O(n) – list by category/extension
    public void listByCategory(String ext) {
        boolean found = false;
        for (Document d : importedDocs) {
            if (d.category.equalsIgnoreCase(ext)) {
                if (!found) System.out.println("Documents with extension ." + ext + ":");
                System.out.println("  " + d);
                found = true;
            }
        }
        if (!found) System.out.println("No documents with extension ." + ext);
    }

    // O(n) – search by title substring
    public void searchByTitle(String query) {
        boolean found = false;
        for (Document d : importedDocs) {
            if (d.title.toLowerCase().contains(query.toLowerCase())) {
                if (!found) System.out.println("Documents matching \"" + query + "\":");
                System.out.println("  " + d);
                found = true;
            }
        }
        if (!found) System.out.println("No documents matching \"" + query + "\"");
    }

    // O(n) – list unique categories (extensions)
    public void listCategories() {
        if (importedDocs.isEmpty()) { System.out.println("No imported documents."); return; }
        List<String> cats = new ArrayList<>();
        for (Document d : importedDocs) {
            if (!cats.contains(d.category)) cats.add(d.category);
        }
        System.out.println("File types found: " + String.join(", ", cats));
    }

    public List<Document> getImportedDocs() { return importedDocs; }

    // O(1) – clear all imported documents
    public void clear() {
        importedDocs.clear();
        nextId = 1;
        System.out.println("Cleared all imported documents.");
    }

    public static void runImportDemo() {
        System.out.println("----- File Import Demo -----");
        System.out.println("This scans a directory and creates Document objects from real files.");
        System.out.println("Example: Enter a directory path like C:\\Users\\YourName\\Documents");
        System.out.println("--------------------------");
    }
}
