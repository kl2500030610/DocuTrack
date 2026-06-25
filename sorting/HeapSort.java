package sorting;

import models.Document;
import trees.BST;

public class HeapSort {

    // O(n log n) – heapsort by accessFrequency descending
    public static void sort(Document[] docs) {
        int n = docs.length;
        for (int i = n / 2 - 1; i >= 0; i--) heapify(docs, n, i);
        for (int i = n - 1; i > 0; i--) {
            Document tmp = docs[0]; docs[0] = docs[i]; docs[i] = tmp;
            heapify(docs, i, 0);
        }
        System.out.println("Top 5 Most Accessed Documents:");
        int count = Math.min(5, docs.length);
        for (int i = 0; i < count; i++) {
            Document d = docs[n - 1 - i];
            System.out.printf("  #%d [%d] %s | Freq: %d%n", i + 1, d.documentId, d.title, d.accessFrequency);
        }
    }

    private static void heapify(Document[] arr, int n, int i) {
        int largest = i;
        int l = 2 * i + 1;
        int r = 2 * i + 2;
        if (l < n && arr[l].accessFrequency > arr[largest].accessFrequency) largest = l;
        if (r < n && arr[r].accessFrequency > arr[largest].accessFrequency) largest = r;
        if (largest != i) {
            Document swap = arr[i]; arr[i] = arr[largest]; arr[largest] = swap;
            heapify(arr, n, largest);
        }
    }

    public static void runDemo() {
        System.out.println("----- CO5: HeapSort Demo -----");
        Document[] docs = BST.createSampleDocs();
        sort(docs);
        System.out.println("--------------------------");
    }
}
