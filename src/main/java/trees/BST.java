package trees;

import models.Document;

public class BST {
    private class Node {
        Document doc;
        Node left, right;
        Node(Document doc) { this.doc = doc; }
    }

    private Node root;

    // O(log n) average – BST insertion
    public void insert(Document d) {
        root = insertRec(root, d);
    }

    private Node insertRec(Node node, Document d) {
        if (node == null) return new Node(d);
        if (d.documentId < node.doc.documentId)
            node.left = insertRec(node.left, d);
        else if (d.documentId > node.doc.documentId)
            node.right = insertRec(node.right, d);
        return node;
    }

    // O(log n) average – BST deletion
    public void delete(int id) {
        root = deleteRec(root, id);
    }

    private Node deleteRec(Node node, int id) {
        if (node == null) return null;
        if (id < node.doc.documentId)
            node.left = deleteRec(node.left, id);
        else if (id > node.doc.documentId)
            node.right = deleteRec(node.right, id);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node min = findMin(node.right);
            node.doc = min.doc;
            node.right = deleteRec(node.right, min.doc.documentId);
        }
        return node;
    }

    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // O(log n) average – BST search
    public Document search(int id) {
        Node cur = root;
        while (cur != null) {
            if (id == cur.doc.documentId) return cur.doc;
            cur = (id < cur.doc.documentId) ? cur.left : cur.right;
        }
        return null;
    }

    // O(n) – inorder traversal
    public void inorder() {
        System.out.println("Inorder traversal (sorted by ID):");
        inorderRec(root);
        System.out.println();
    }

    private void inorderRec(Node node) {
        if (node == null) return;
        inorderRec(node.left);
        printDoc(node.doc);
        inorderRec(node.right);
    }

    // O(n) – preorder traversal
    public void preorder() {
        System.out.println("Preorder traversal:");
        preorderRec(root);
        System.out.println();
    }

    private void preorderRec(Node node) {
        if (node == null) return;
        printDoc(node.doc);
        preorderRec(node.left);
        preorderRec(node.right);
    }

    // O(n) – postorder traversal
    public void postorder() {
        System.out.println("Postorder traversal:");
        postorderRec(root);
        System.out.println();
    }

    private void postorderRec(Node node) {
        if (node == null) return;
        postorderRec(node.left);
        postorderRec(node.right);
        printDoc(node.doc);
    }

    private void printDoc(Document d) {
        System.out.printf("[%d] %s | %s | %s | Freq: %d%n",
                d.documentId, d.title, d.author, d.category, d.accessFrequency);
    }

    public static void runDemo() {
        System.out.println("----- CO1: BST Demo -----");
        BST bst = new BST();
        Document[] docs = createSampleDocs();
        System.out.println("Inserting 10 documents...");
        for (Document d : docs) bst.insert(d);
        bst.inorder();

        System.out.println("Searching for ID 105...");
        Document found = bst.search(105);
        if (found != null) System.out.println("FOUND: " + found.title);
        else System.out.println("Document not found.");

        System.out.println("Searching for ID 999...");
        found = bst.search(999);
        if (found != null) System.out.println("FOUND: " + found.title);
        else System.out.println("Document not found.");

        System.out.println("Deleting ID 103...");
        bst.delete(103);
        bst.inorder();
        System.out.println("--------------------------");
    }

    public static Document[] createSampleDocs() {
        return new Document[]{
            new Document(101, "Network Security Handbook", "Alice", "Security", 1700000000L, 45, 1200),
            new Document(102, "Database Design Manual", "Bob", "Database", 1700100000L, 30, 800),
            new Document(103, "AI Research Paper", "Carol", "AI", 1700200000L, 60, 2400),
            new Document(104, "Cloud Architecture Guide", "Dave", "Cloud", 1700300000L, 25, 1500),
            new Document(105, "Cyber Threat Intelligence Report", "Eve", "Security", 1700400000L, 80, 900),
            new Document(106, "Operating Systems Deep Dive", "Frank", "Systems", 1700500000L, 35, 1800),
            new Document(107, "Compiler Design Notes", "Grace", "Languages", 1700600000L, 20, 1100),
            new Document(108, "Linear Algebra for ML", "Hank", "Math", 1700700000L, 55, 1300),
            new Document(109, "Web Protocols Reference", "Ivy", "Networking", 1700800000L, 40, 700),
            new Document(110, "Distributed Systems Primer", "Jack", "Systems", 1700900000L, 50, 1600)
        };
    }
}
