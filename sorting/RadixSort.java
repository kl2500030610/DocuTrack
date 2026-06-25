package sorting;

public class RadixSort {

    // O(d * (n + k)) – LSD Radix Sort on document IDs
    public static void sortIds(int[] docIds) {
        System.out.println("RadixSort (LSD) on document IDs:");
        System.out.print("Before: ");
        printArray(docIds);
        if (docIds.length == 0) return;
        int max = docIds[0];
        for (int id : docIds) if (id > max) max = id;
        for (int exp = 1; max / exp > 0; exp *= 10)
            countingSortByDigit(docIds, exp);
        System.out.print("After:  ");
        printArray(docIds);
    }

    private static void countingSortByDigit(int[] arr, int exp) {
        int n = arr.length;
        int[] output = new int[n];
        int[] count = new int[10];
        for (int i = 0; i < n; i++) count[(arr[i] / exp) % 10]++;
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            int digit = (arr[i] / exp) % 10;
            output[count[digit] - 1] = arr[i];
            count[digit]--;
        }
        for (int i = 0; i < n; i++) arr[i] = output[i];
    }

    private static void printArray(int[] arr) {
        System.out.print("[");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) System.out.print(", ");
            System.out.print(arr[i]);
        }
        System.out.println("]");
    }

    public static void runDemo() {
        System.out.println("----- CO5: RadixSort Demo -----");
        int[] ids = {170, 102, 205, 113, 99, 141, 108, 156, 103, 110};
        sortIds(ids);
        System.out.println("--------------------------");
    }
}
