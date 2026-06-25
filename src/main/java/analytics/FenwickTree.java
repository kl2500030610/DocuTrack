package analytics;

public class FenwickTree {
    private int[] bit;
    private int n;

    public FenwickTree(int size) {
        n = size;
        bit = new int[n + 1];
    }

    // O(log n) – point update with delta
    public void update(int i, int delta) {
        i++;
        while (i <= n) {
            bit[i] += delta;
            i += i & -i;
        }
    }

    // O(log n) – prefix sum [0, i]
    public int prefixSum(int i) {
        int orig = i;
        i++;
        int sum = 0;
        while (i > 0) {
            sum += bit[i];
            i -= i & -i;
        }
        System.out.println("Prefix sum [0.." + orig + "] = " + sum);
        return sum;
    }

    // O(log n) – range sum [l, r]
    public int rangeSum(int l, int r) {
        int res = prefixSumInternal(r) - prefixSumInternal(l - 1);
        System.out.println("Range sum [" + l + ".." + r + "] = " + res);
        return res;
    }

    private int prefixSumInternal(int i) {
        i++;
        int sum = 0;
        while (i > 0) {
            sum += bit[i];
            i -= i & -i;
        }
        return sum;
    }

    public static void runDemo() {
        System.out.println("----- CO2: Fenwick Tree Demo -----");
        int[] data = {10, 20, 30, 40, 50, 60, 70, 80};
        System.out.print("Cumulative usage data: ");
        java.util.Arrays.stream(data).forEach(v -> System.out.print(v + " "));
        System.out.println();
        FenwickTree ft = new FenwickTree(data.length);
        for (int i = 0; i < data.length; i++) ft.update(i, data[i]);
        ft.prefixSum(4);
        ft.rangeSum(2, 6);
        System.out.println("Updating index 3 with delta +15...");
        ft.update(3, 15);
        ft.rangeSum(2, 6);
        System.out.println("--------------------------");
    }
}
