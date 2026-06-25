package analytics;

public class SegmentTree {
    private int[] tree;
    private int n;

    // O(n) – build segment tree from array
    public void build(int[] arr) {
        n = arr.length;
        tree = new int[4 * n];
        buildRec(arr, 0, 0, n - 1);
    }

    private void buildRec(int[] arr, int node, int l, int r) {
        if (l == r) {
            tree[node] = arr[l];
            return;
        }
        int m = l + (r - l) / 2;
        buildRec(arr, 2 * node + 1, l, m);
        buildRec(arr, 2 * node + 2, m + 1, r);
        tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
    }

    // O(log n) – range sum query
    public int query(int l, int r) {
        int res = queryRec(0, 0, n - 1, l, r);
        System.out.println("Access sum for docs [" + l + ".." + r + "] = " + res);
        return res;
    }

    private int queryRec(int node, int nl, int nr, int ql, int qr) {
        if (ql <= nl && nr <= qr) return tree[node];
        if (nr < ql || nl > qr) return 0;
        int m = nl + (nr - nl) / 2;
        return queryRec(2 * node + 1, nl, m, ql, qr)
             + queryRec(2 * node + 2, m + 1, nr, ql, qr);
    }

    // O(log n) – point update
    public void update(int idx, int newVal) {
        updateRec(0, 0, n - 1, idx, newVal);
    }

    private void updateRec(int node, int l, int r, int idx, int val) {
        if (l == r) {
            tree[node] = val;
            return;
        }
        int m = l + (r - l) / 2;
        if (idx <= m)
            updateRec(2 * node + 1, l, m, idx, val);
        else
            updateRec(2 * node + 2, m + 1, r, idx, val);
        tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
    }

    public static void runDemo() {
        System.out.println("----- CO2: Segment Tree Demo -----");
        int[] freq = {45, 30, 60, 25, 80, 35, 20, 55, 40, 50};
        System.out.print("Access frequencies: ");
        java.util.Arrays.stream(freq).forEach(v -> System.out.print(v + " "));
        System.out.println();
        SegmentTree st = new SegmentTree();
        st.build(freq);
        st.query(2, 6);
        System.out.println("Updating index 4 to 90...");
        st.update(4, 90);
        st.query(2, 6);
        System.out.println("--------------------------");
    }
}
