package sorting;

import java.util.Comparator;
import models.Document;
import trees.BST;

public class QuickSort {

    public static final Comparator<Document> BY_FREQ_DESC = (a, b) -> b.accessFrequency - a.accessFrequency;

    // O(n log n) average – quicksort with comparator
    public static void sort(Document[] docs, int lo, int hi, Comparator<Document> cmp) {
        if (lo >= hi) return;
        int pi = partition(docs, lo, hi, cmp);
        sort(docs, lo, pi - 1, cmp);
        sort(docs, pi + 1, hi, cmp);
    }

    private static int partition(Document[] arr, int lo, int hi, Comparator<Document> cmp) {
        Document pivot = arr[hi];
        int i = lo - 1;
        for (int j = lo; j < hi; j++) {
            if (cmp.compare(arr[j], pivot) <= 0) {
                i++;
                Document tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
            }
        }
        Document tmp = arr[i + 1]; arr[i + 1] = arr[hi]; arr[hi] = tmp;
        return i + 1;
    }

    public static void runDemo() {
        System.out.println("----- CO5: QuickSort Demo (by Frequency Descending) -----");
        Document[] docs = BST.createSampleDocs();
        sort(docs, 0, docs.length - 1, BY_FREQ_DESC);
        System.out.println("Ranked list (most accessed first):");
        int rank = 1;
        for (Document d : docs) {
            System.out.printf("  #%d [%d] %s | Freq: %d%n", rank++, d.documentId, d.title, d.accessFrequency);
        }
        System.out.println("--------------------------");
    }
}
