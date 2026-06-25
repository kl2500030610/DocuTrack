package trees;

public class BTree {
    private static final int T = 3;
    private class BTreeNode {
        int n;
        int[] keys;
        String[] titles;
        BTreeNode[] children;
        boolean leaf;
        BTreeNode(boolean leaf) {
            this.leaf = leaf;
            keys = new int[2 * T - 1];
            titles = new String[2 * T - 1];
            children = new BTreeNode[2 * T];
            n = 0;
        }
    }

    private BTreeNode root;

    // O(t log_t n) – B-tree search
    public String search(int key) {
        return (root == null) ? null : searchRec(root, key);
    }

    private String searchRec(BTreeNode node, int key) {
        int i = 0;
        while (i < node.n && key > node.keys[i]) i++;
        if (i < node.n && key == node.keys[i]) return node.titles[i];
        if (node.leaf) return null;
        return searchRec(node.children[i], key);
    }

    // O(t log_t n) – B-tree insertion with full split logic
    public void insert(int key, String title) {
        if (root == null) {
            root = new BTreeNode(true);
            root.keys[0] = key;
            root.titles[0] = title;
            root.n = 1;
            return;
        }
        if (root.n == 2 * T - 1) {
            BTreeNode s = new BTreeNode(false);
            s.children[0] = root;
            splitChild(s, 0, root);
            int i = (s.keys[0] < key) ? 1 : 0;
            insertNonFull(s.children[i], key, title);
            root = s;
        } else {
            insertNonFull(root, key, title);
        }
    }

    // O(t) – split full child
    private void splitChild(BTreeNode parent, int idx, BTreeNode full) {
        BTreeNode z = new BTreeNode(full.leaf);
        z.n = T - 1;
        for (int j = 0; j < T - 1; j++) {
            z.keys[j] = full.keys[j + T];
            z.titles[j] = full.titles[j + T];
        }
        if (!full.leaf) {
            for (int j = 0; j < T; j++)
                z.children[j] = full.children[j + T];
        }
        full.n = T - 1;
        for (int j = parent.n; j >= idx + 1; j--)
            parent.children[j + 1] = parent.children[j];
        parent.children[idx + 1] = z;
        for (int j = parent.n - 1; j >= idx; j--) {
            parent.keys[j + 1] = parent.keys[j];
            parent.titles[j + 1] = parent.titles[j];
        }
        parent.keys[idx] = full.keys[T - 1];
        parent.titles[idx] = full.titles[T - 1];
        parent.n++;
    }

    // O(t) – insert into non-full node
    private void insertNonFull(BTreeNode node, int key, String title) {
        int i = node.n - 1;
        if (node.leaf) {
            while (i >= 0 && key < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                node.titles[i + 1] = node.titles[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.titles[i + 1] = title;
            node.n++;
        } else {
            while (i >= 0 && key < node.keys[i]) i--;
            i++;
            if (node.children[i].n == 2 * T - 1) {
                splitChild(node, i, node.children[i]);
                if (key > node.keys[i]) i++;
            }
            insertNonFull(node.children[i], key, title);
        }
    }

    // O(n) – print B-tree level by level
    public void printTree() {
        if (root == null) { System.out.println("Tree is empty."); return; }
        java.util.Queue<BTreeNode> q = new java.util.LinkedList<>();
        java.util.Queue<Integer> lq = new java.util.LinkedList<>();
        q.add(root);
        lq.add(0);
        int curLevel = -1;
        while (!q.isEmpty()) {
            BTreeNode node = q.poll();
            int lvl = lq.poll();
            if (lvl != curLevel) {
                if (curLevel != -1) System.out.print(" | ");
                System.out.print("Level " + lvl + ": ");
                curLevel = lvl;
            }
            System.out.print("[");
            for (int i = 0; i < node.n; i++) {
                if (i > 0) System.out.print(", ");
                System.out.print(node.keys[i]);
            }
            System.out.print("] ");
            if (!node.leaf) {
                for (int i = 0; i <= node.n; i++) {
                    q.add(node.children[i]);
                    lq.add(lvl + 1);
                }
            }
        }
        System.out.println();
    }

    public static void runDemo() {
        System.out.println("----- CO2: B-Tree Demo -----");
        BTree bt = new BTree();
        String[][] data = {
            {"Network Security Handbook", "Database Design Manual", "AI Research Paper", "Cloud Architecture Guide"},
            {"Cyber Threat Intelligence Report", "Operating Systems Deep Dive", "Compiler Design Notes", "Linear Algebra for ML"},
            {"Web Protocols Reference", "Distributed Systems Primer"}
        };
        int id = 101;
        for (String[] group : data) {
            for (String title : group) {
                System.out.println("Inserting key " + id + " -> " + title);
                bt.insert(id, title);
                id++;
            }
        }
        System.out.println("\nB-Tree structure:");
        bt.printTree();

        System.out.println("\nSearching for key 105...");
        String res = bt.search(105);
        System.out.println((res != null) ? "Found: " + res : "Not found.");

        System.out.println("Searching for key 200...");
        res = bt.search(200);
        System.out.println((res != null) ? "Found: " + res : "Not found.");
        System.out.println("--------------------------");
    }
}
