package trees;

import java.util.ArrayList;
import java.util.List;
import models.Document;
import trees.BST;

public class BPlusTree {
    private static final int T = 3;
    private class BPlusNode {
        int n;
        long[] keys;
        int[] values;
        BPlusNode[] children;
        BPlusNode next, prev;
        boolean leaf;
        BPlusNode(boolean leaf) {
            this.leaf = leaf;
            keys = new long[2 * T - 1];
            values = new int[2 * T - 1];
            children = new BPlusNode[2 * T];
            n = 0;
        }
    }

    private BPlusNode root;

    // O(t log_t n) – B+ tree insert
    public void insert(long timestamp, int docId) {
        if (root == null) {
            root = new BPlusNode(true);
            root.keys[0] = timestamp;
            root.values[0] = docId;
            root.n = 1;
            return;
        }
        if (root.n == 2 * T - 1) {
            BPlusNode s = new BPlusNode(false);
            s.children[0] = root;
            splitChild(s, 0, root);
            int i = (s.keys[0] < timestamp) ? 1 : 0;
            insertNonFull(s.children[i], timestamp, docId);
            root = s;
        } else {
            insertNonFull(root, timestamp, docId);
        }
    }

    private void splitChild(BPlusNode parent, int idx, BPlusNode full) {
        BPlusNode z = new BPlusNode(full.leaf);
        z.n = T - 1;
        for (int j = 0; j < T - 1; j++) {
            z.keys[j] = full.keys[j + T];
            z.values[j] = full.values[j + T];
        }
        if (!full.leaf) {
            for (int j = 0; j < T; j++)
                z.children[j] = full.children[j + T];
        }
        if (full.leaf) {
            z.next = full.next;
            z.prev = full;
            if (full.next != null) full.next.prev = z;
            full.next = z;
        }
        full.n = T - 1;
        for (int j = parent.n; j >= idx + 1; j--)
            parent.children[j + 1] = parent.children[j];
        parent.children[idx + 1] = z;
        for (int j = parent.n - 1; j >= idx; j--) {
            parent.keys[j + 1] = parent.keys[j];
            parent.values[j + 1] = parent.values[j];
        }
        parent.keys[idx] = full.keys[T - 1];
        parent.values[idx] = (full.leaf) ? full.values[T - 1] : (int) z.keys[0];
        parent.n++;
    }

    private void insertNonFull(BPlusNode node, long timestamp, int docId) {
        int i = node.n - 1;
        if (node.leaf) {
            while (i >= 0 && timestamp < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                node.values[i + 1] = node.values[i];
                i--;
            }
            node.keys[i + 1] = timestamp;
            node.values[i + 1] = docId;
            node.n++;
        } else {
            while (i >= 0 && timestamp < node.keys[i]) i--;
            i++;
            if (node.children[i].n == 2 * T - 1) {
                splitChild(node, i, node.children[i]);
                if (timestamp > node.keys[i]) i++;
            }
            insertNonFull(node.children[i], timestamp, docId);
        }
    }

    // O(t log_t n + k) – range query using leaf linked list
    public List<Integer> rangeQuery(long start, long end) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        BPlusNode leaf = findLeaf(root, start);
        while (leaf != null) {
            for (int i = 0; i < leaf.n; i++) {
                if (leaf.keys[i] >= start && leaf.keys[i] <= end)
                    result.add(leaf.values[i]);
                if (leaf.keys[i] > end) return result;
            }
            leaf = leaf.next;
        }
        return result;
    }

    private BPlusNode findLeaf(BPlusNode node, long key) {
        if (node.leaf) return node;
        int i = 0;
        while (i < node.n && key >= node.keys[i]) i++;
        return findLeaf(node.children[i], key);
    }

    // O(n) – print all leaves left to right
    public void printLeaves() {
        if (root == null) { System.out.println("Empty tree."); return; }
        BPlusNode leaf = root;
        while (!leaf.leaf) leaf = leaf.children[0];
        System.out.println("Leaf nodes (left to right):");
        while (leaf != null) {
            System.out.print("[");
            for (int i = 0; i < leaf.n; i++) {
                if (i > 0) System.out.print(", ");
                System.out.print(leaf.keys[i] + "->" + leaf.values[i]);
            }
            System.out.print("] ");
            leaf = leaf.next;
        }
        System.out.println();
    }

    public static void runDemo() {
        System.out.println("----- CO2: B+ Tree Range Query Demo -----");
        BPlusTree bpt = new BPlusTree();
        Document[] docs = BST.createSampleDocs();
        System.out.println("Inserting documents by timestamp...");
        for (Document d : docs) {
            System.out.println("  Insert ts=" + d.creationTimestamp + " -> docId=" + d.documentId);
            bpt.insert(d.creationTimestamp, d.documentId);
        }
        bpt.printLeaves();
        long start = 1700200000L;
        long end = 1700700000L;
        System.out.println("Range query [" + start + ", " + end + "]:");
        List<Integer> ids = bpt.rangeQuery(start, end);
        System.out.println("Documents in range: " + ids);
        System.out.println("--------------------------");
    }
}
