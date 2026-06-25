package sorting;

import java.util.Comparator;
import models.Document;
import trees.BST;

public class MergeSort {

    public static final Comparator<Document> BY_TITLE = Comparator.comparing(d -> d.title);

    // O(n log n) – merge sort with comparator
    public static void sort(Document[] docs, Comparator<Document> cmp) {
        if (docs.length < 2) return;
        mergeSort(docs, 0, docs.length - 1, cmp);
        System.out.println("MergeSort by title:");
        for (Document d : docs) {
            System.out.printf("  [%d] %s | Author: %s%n", d.documentId, d.title, d.author);
        }
    }

    private static void mergeSort(Document[] arr, int l, int r, Comparator<Document> cmp) {
        if (l >= r) return;
        int m = l + (r - l) / 2;
        mergeSort(arr, l, m, cmp);
        mergeSort(arr, m + 1, r, cmp);
        merge(arr, l, m, r, cmp);
    }

    private static void merge(Document[] arr, int l, int m, int r, Comparator<Document> cmp) {
        Document[] L = new Document[m - l + 1];
        Document[] R = new Document[r - m];
        for (int i = 0; i < L.length; i++) L[i] = arr[l + i];
        for (int i = 0; i < R.length; i++) R[i] = arr[m + 1 + i];
        int i = 0, j = 0, k = l;
        while (i < L.length && j < R.length)
            arr[k++] = (cmp.compare(L[i], R[j]) <= 0) ? L[i++] : R[j++];
        while (i < L.length) arr[k++] = L[i++];
        while (j < R.length) arr[k++] = R[j++];
    }

    public static void runDemo() {
        System.out.println("----- CO5: MergeSort Demo -----");
        Document[] docs = BST.createSampleDocs();
        sort(docs, BY_TITLE);
        System.out.println("--------------------------");
    }
}
