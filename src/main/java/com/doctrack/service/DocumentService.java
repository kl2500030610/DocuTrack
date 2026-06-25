package com.doctrack.service;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import models.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.doctrack.repository.DocumentRepository;
import trees.*;
import graphs.*;
import sorting.*;
import dp.*;
import analytics.*;

@Service
public class DocumentService {
    @Autowired
    private DocumentRepository repo;

    public Document addDocument(int id, String title, String author, String category,
                                 long timestamp, int freq) {
        Document d = new Document(id, title, author, category, timestamp, freq, 100);
        return repo.save(d);
    }

    public Document addDocumentAutoId(String title, String author, String category,
                                       long timestamp, int freq) {
        int maxId = repo.findAll().stream().mapToInt(d -> d.documentId).max().orElse(0);
        Document d = new Document(maxId + 1, title, author, category, timestamp, freq, 100);
        return repo.save(d);
    }

    public boolean idExists(int id) {
        return repo.findById(id).isPresent();
    }

    public List<Document> getAllDocs() {
        return repo.findAll();
    }

    public Document findById(int id) {
        return repo.findById(id).orElse(null);
    }

    public List<Document> findInDateRange(long start, long end) {
        return repo.findByCreationTimestampBetween(start, end);
    }

    public int nextAvailableId() {
        return repo.findAll().stream().mapToInt(d -> d.documentId).max().orElse(0) + 1;
    }

    // ── BST Display ──

    public String displayBST() {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return "No documents.";
        BST bst = new BST();
        for (Document d : all) bst.insert(d);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        bst.inorder();
        ps.println();
        bst.preorder();
        ps.println();
        bst.postorder();
        System.setOut(old);
        return baos.toString();
    }

    // ── AVL Display ──

    public String displayAVL() {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return "No documents.";
        AVLTree avl = new AVLTree();
        for (Document d : all) avl.insert(d);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        avl.inorder();
        System.setOut(old);
        return baos.toString();
    }

    // ── BTree Display ──

    public String displayBTree() {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return "No documents.";
        BTree bt = new BTree();
        for (Document d : all) bt.insert(d.documentId, d.title);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        bt.printTree();
        System.setOut(old);
        return baos.toString();
    }

    // ── BST Search ──

    public Document searchBST(int id) {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return null;
        BST bst = new BST();
        for (Document d : all) bst.insert(d);
        return bst.search(id);
    }

    // ── Date Range using B+Tree ──

    public String dateRangeQuery(long start, long end) {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return "No documents.";
        BPlusTree bpt = new BPlusTree();
        for (Document d : all) bpt.insert(d.creationTimestamp, d.documentId);
        List<Integer> ids = bpt.rangeQuery(start, end);
        StringBuilder sb = new StringBuilder("Documents between " + new Date(start) + " and " + new Date(end) + ":\n");
        if (ids.isEmpty()) {
            sb.append("None found.");
        } else {
            for (int docId : ids) {
                for (Document d : all) {
                    if (d.documentId == docId) {
                        sb.append("  [").append(docId).append("] ").append(d.title)
                          .append(" | ").append(new Date(d.creationTimestamp)).append("\n");
                    }
                }
            }
        }
        return sb.toString();
    }

    // ── Graph Operations ──

    private DocumentGraph buildGraph(List<Document> all) {
        DocumentGraph g = new DocumentGraph();
        for (Document d : all) g.addDocument(d.documentId, d.title);
        if (all.size() > 1) {
            for (int i = 0; i < all.size() - 1; i++) {
                g.addReference(all.get(i).documentId, all.get(i + 1).documentId, 1 + (i % 5));
            }
        }
        return g;
    }

    public String bfs(int startId) {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return "No documents.";
        DocumentGraph g = buildGraph(all);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        g.bfs(startId);
        System.setOut(old);
        return baos.toString();
    }

    public String dfs(int startId) {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return "No documents.";
        DocumentGraph g = buildGraph(all);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        g.dfs(startId);
        System.setOut(old);
        return baos.toString();
    }

    public String detectCycle() {
        List<Document> all = repo.findAll();
        if (all.isEmpty()) return "No documents.";
        DocumentGraph g = buildGraph(all);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        boolean hasCycle = g.detectCycle();
        if (!hasCycle) ps.println("No cycles detected.");
        System.setOut(old);
        return baos.toString();
    }
}
