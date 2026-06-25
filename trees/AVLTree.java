package trees;

import models.Document;

public class AVLTree {
    private class Node {
        Document doc;
        Node left, right;
        int height;
        Node(Document doc) { this.doc = doc; this.height = 1; }
    }

    private Node root;

    // O(1) – get height of node
    private int getHeight(Node n) {
        return (n == null) ? 0 : n.height;
    }

    // O(1) – compute balance factor
    private int getBalanceFactor(Node n) {
        return (n == null) ? 0 : getHeight(n.left) - getHeight(n.right);
    }

    private int max(int a, int b) { return (a > b) ? a : b; }

    // O(1) – LL rotation
    private Node rotateLL(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = max(getHeight(y.left), getHeight(y.right)) + 1;
        x.height = max(getHeight(x.left), getHeight(x.right)) + 1;
        return x;
    }

    // O(1) – RR rotation
    private Node rotateRR(Node y) {
        Node x = y.right;
        Node T2 = x.left;
        x.left = y;
        y.right = T2;
        y.height = max(getHeight(y.left), getHeight(y.right)) + 1;
        x.height = max(getHeight(x.left), getHeight(x.right)) + 1;
        return x;
    }

    // O(1) – LR rotation (LL then RR)
    private Node rotateLR(Node y) {
        y.left = rotateRR(y.left);
        return rotateLL(y);
    }

    // O(1) – RL rotation (RR then LL)
    private Node rotateRL(Node y) {
        y.right = rotateLL(y.right);
        return rotateRR(y);
    }

    // O(log n) – AVL insertion with rotation
    public void insert(Document d) {
        root = insertRec(root, d);
    }

    private Node insertRec(Node node, Document d) {
        if (node == null) return new Node(d);
        if (d.documentId < node.doc.documentId)
            node.left = insertRec(node.left, d);
        else if (d.documentId > node.doc.documentId)
            node.right = insertRec(node.right, d);
        else
            return node;

        node.height = 1 + max(getHeight(node.left), getHeight(node.right));
        int bf = getBalanceFactor(node);

        if (bf > 1 && d.documentId < node.left.doc.documentId) return rotateLL(node);
        if (bf < -1 && d.documentId > node.right.doc.documentId) return rotateRR(node);
        if (bf > 1 && d.documentId > node.left.doc.documentId) return rotateLR(node);
        if (bf < -1 && d.documentId < node.right.doc.documentId) return rotateRL(node);

        return node;
    }

    // O(log n) – AVL deletion with rotation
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
            if (node.left == null || node.right == null) {
                Node temp = (node.left != null) ? node.left : node.right;
                if (temp == null) return null;
                else node = temp;
            } else {
                Node min = findMin(node.right);
                node.doc = min.doc;
                node.right = deleteRec(node.right, min.doc.documentId);
            }
        }
        if (node == null) return node;
        node.height = 1 + max(getHeight(node.left), getHeight(node.right));
        int bf = getBalanceFactor(node);
        if (bf > 1 && getBalanceFactor(node.left) >= 0) return rotateLL(node);
        if (bf > 1 && getBalanceFactor(node.left) < 0) return rotateLR(node);
        if (bf < -1 && getBalanceFactor(node.right) <= 0) return rotateRR(node);
        if (bf < -1 && getBalanceFactor(node.right) > 0) return rotateRL(node);
        return node;
    }

    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // O(log n) – AVL search
    public Document search(int id) {
        Node cur = root;
        while (cur != null) {
            if (id == cur.doc.documentId) return cur.doc;
            cur = (id < cur.doc.documentId) ? cur.left : cur.right;
        }
        return null;
    }

    // O(n) – inorder traversal with balance factor
    public void inorder() {
        System.out.println("AVL Inorder traversal (with balance factors):");
        inorderRec(root);
        System.out.println();
    }

    private void inorderRec(Node node) {
        if (node == null) return;
        inorderRec(node.left);
        System.out.printf("[%d] %s (bf=%d)%n", node.doc.documentId, node.doc.title, getBalanceFactor(node));
        inorderRec(node.right);
    }

    public static void runDemo() {
        System.out.println("----- CO1: AVL Tree Demo -----");
        AVLTree avl = new AVLTree();
        Document[] docs = BST.createSampleDocs();
        System.out.println("Inserting 10 documents into AVL tree...");
        for (Document d : docs) avl.insert(d);
        avl.inorder();

        System.out.println("Searching for ID 108...");
        Document found = avl.search(108);
        if (found != null) System.out.println("FOUND: " + found.title);
        else System.out.println("Document not found.");

        System.out.println("Deleting ID 106...");
        avl.delete(106);
        avl.inorder();
        System.out.println("--------------------------");
    }
}
