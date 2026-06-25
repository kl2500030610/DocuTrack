package dp;

public class Knapsack {

    // O(n * capacity) – 0/1 Knapsack DP with backtracking
    public static int knapsack01(int capacity, int[] weights, int[] values, String[] names) {
        int n = values.length;
        int[][] dp = new int[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                if (weights[i - 1] <= w)
                    dp[i][w] = Math.max(values[i - 1] + dp[i - 1][w - weights[i - 1]], dp[i - 1][w]);
                else
                    dp[i][w] = dp[i - 1][w];
            }
        }
        System.out.println("0/1 Knapsack DP Table:");
        System.out.print("     ");
        for (int w = 0; w <= capacity; w++) System.out.printf("%4d", w);
        System.out.println();
        for (int i = 0; i <= n; i++) {
            if (i == 0) System.out.print("  0  ");
            else System.out.printf("%3d  ", i);
            for (int w = 0; w <= capacity; w++) System.out.printf("%4d", dp[i][w]);
            System.out.println();
        }
        System.out.println("Maximum value: " + dp[n][capacity]);
        System.out.print("Selected documents: ");
        int w = capacity;
        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                System.out.print("[" + names[i - 1] + "] ");
                w -= weights[i - 1];
            }
        }
        System.out.println();
        return dp[n][capacity];
    }

    // O(n log n) – Fractional Knapsack greedy by value/weight ratio
    public static double fractionalKnapsack(int capacity, int[] weights, int[] values, String[] names) {
        int n = values.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        double[] ratio = new double[n];
        for (int i = 0; i < n; i++) ratio[i] = (double) values[i] / weights[i];
        java.util.Arrays.sort(idx, (a, b) -> Double.compare(ratio[b], ratio[a]));

        double totalValue = 0;
        int remaining = capacity;
        for (int i = 0; i < n; i++) {
            int j = idx[i];
            String name = names[j];
            if (weights[j] <= remaining) {
                System.out.printf("  Take all of %s (value=%d, weight=%d, ratio=%.2f)%n",
                        name, values[j], weights[j], ratio[j]);
                totalValue += values[j];
                remaining -= weights[j];
            } else {
                double fraction = (double) remaining / weights[j];
                System.out.printf("  Take %.2f of %s (value=%d, weight=%d, ratio=%.2f)%n",
                        fraction, name, values[j], weights[j], ratio[j]);
                totalValue += values[j] * fraction;
                break;
            }
        }
        System.out.println("Total value (fractional): " + String.format("%.2f", totalValue));
        return totalValue;
    }

    public static void runDemo() {
        System.out.println("----- CO6: Knapsack Demo -----");
        System.out.println("--- 0/1 Knapsack ---");
        String[] names = {"Network Security", "Database Design", "AI Research", "Cloud Guide", "Cyber Report"};
        int[] values = {45, 30, 60, 25, 80};
        int[] weights = {12, 8, 24, 15, 9};
        knapsack01(30, weights, values, names);
        System.out.println();
        System.out.println("--- Fractional Knapsack ---");
        String[] fracNames = {"Security HB", "DB Manual", "AI Paper", "Cloud Arch", "Cyber Report", "OS Dive"};
        int[] fracValues = {45, 30, 60, 25, 80, 35};
        int[] fracWeights = {12, 8, 24, 15, 9, 18};
        fractionalKnapsack(40, fracWeights, fracValues, fracNames);
        System.out.println("--------------------------");
    }
}
