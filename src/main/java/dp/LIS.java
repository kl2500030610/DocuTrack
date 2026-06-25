package dp;

public class LIS {

    // O(n^2) – LIS with parent tracking for reconstruction
    public static int lis(int[] trend) {
        int n = trend.length;
        if (n == 0) { System.out.println("LIS length: 0"); return 0; }
        int[] dp = new int[n];
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            parent[i] = -1;
        }
        int maxLen = 1, lastIdx = 0;
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (trend[j] < trend[i] && dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1;
                    parent[i] = j;
                }
            }
            if (dp[i] > maxLen) {
                maxLen = dp[i];
                lastIdx = i;
            }
        }
        System.out.println("LIS length: " + maxLen);
        int[] seq = new int[maxLen];
        int idx = maxLen - 1;
        for (int i = lastIdx; i >= 0; i = parent[i]) {
            seq[idx--] = trend[i];
            if (parent[i] == -1) break;
        }
        System.out.print("Subsequence: [");
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) System.out.print(", ");
            System.out.print(seq[i]);
        }
        System.out.println("]");
        return maxLen;
    }

    public static void runDemo() {
        System.out.println("----- CO6: LIS (Usage Trend Analysis) Demo -----");
        int[] trend = {10, 22, 9, 33, 21, 50, 41, 60, 80};
        System.out.print("Usage trend data: ");
        java.util.Arrays.stream(trend).forEach(v -> System.out.print(v + " "));
        System.out.println();
        lis(trend);
        System.out.println("--------------------------");
    }
}
