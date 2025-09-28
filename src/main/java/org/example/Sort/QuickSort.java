package org.example.sort;

import org.example.daa.metrics.Metrics;
import org.example.daa.util.SortUtils;

import java.util.concurrent.ThreadLocalRandom;

/**
 * QuickSort:
 * - randomized pivot
 * - recurse into smaller partition, iterate into larger (tail recursion elimination)
 * - cutoff -> insertion sort
 */
public final class QuickSort {
    private QuickSort() {}

    public static <T extends Comparable<T>> void sort(T[] a, Metrics m) {
        if (a == null || a.length < 2) return;
        sort(a, 0, a.length - 1, m);
    }

    private static <T extends Comparable<T>> void sort(T[] a, int l, int r, Metrics m) {
        final int CUTOFF = 16;
        int lo = l, hi = r;
        while (lo < hi) {
            if (hi - lo + 1 <= CUTOFF) {
                SortUtils.insertionSort(a, lo, hi, m);
                return;
            }
            m.enterRecursion();
            try {
                int pivotIndex = ThreadLocalRandom.current().nextInt(lo, hi + 1);
                SortUtils.swap(a, pivotIndex, hi, m);
                int store = lo;
                for (int i = lo; i < hi; i++) {
                    if (SortUtils.cmp(a[i], a[hi], m) < 0) {
                        SortUtils.swap(a, i, store, m);
                        store++;
                    }
                }
                SortUtils.swap(a, store, hi, m);
                int leftSize = store - lo;
                int rightSize = hi - store;
                if (leftSize < rightSize) {
                    sort(a, lo, store - 1, m);
                    lo = store + 1;
                } else {
                    sort(a, store + 1, hi, m);
                    hi = store - 1;
                }
            } finally {
                m.exitRecursion();
            }
        }
    }
}
