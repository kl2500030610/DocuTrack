package dp;

import java.util.ArrayList;
import java.util.List;

public class ActivitySelection {

    // O(n log n) – greedy activity selection by earliest finish time
    public static List<String> select(int[] start, int[] end, String[] taskNames) {
        int n = start.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        java.util.Arrays.sort(idx, (a, b) -> Integer.compare(end[a], end[b]));

        List<String> selected = new ArrayList<>();
        int lastEnd = 0;
        for (int i = 0; i < n; i++) {
            int j = idx[i];
            if (start[j] >= lastEnd) {
                selected.add(taskNames[j]);
                System.out.println("  Selected: " + taskNames[j] + " [" + start[j] + "-" + end[j] + "]");
                lastEnd = end[j];
            }
        }
        System.out.println("Total activities selected: " + selected.size());
        return selected;
    }

    public static void runDemo() {
        System.out.println("----- CO6: Activity Selection Demo -----");
        int[] start = {1, 3, 0, 5, 8, 5};
        int[] end =   {2, 4, 6, 7, 9, 9};
        String[] tasks = {
            "Network Security Review", "Database Optimization", "AI Model Training",
            "Cloud Migration", "Threat Analysis", "OS Update"
        };
        System.out.println("Available tasks (start-end):");
        for (int i = 0; i < start.length; i++)
            System.out.println("  " + tasks[i] + " [" + start[i] + "-" + end[i] + "]");
        System.out.println("Selected activities (earliest finish first):");
        select(start, end, tasks);
        System.out.println("--------------------------");
    }
}
