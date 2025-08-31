package com.adomlogistics.util;

import com.adomlogistics.ds.CustomArrayList;

import java.util.Comparator;

public class Sorters {

    public static <T> void insertionSort(CustomArrayList<T> list, Comparator<T> cmp) {
        for (int i = 1; i < list.size(); i++) {
            T key = list.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(list.get(j), key) > 0) {
                list.set(j+1, list.get(j));
                j--;
            }
            list.set(j+1, key);
        }
    }

    public static <T> void mergeSort(CustomArrayList<T> list, Comparator<T> cmp) {
        if (list.size() < 2) return;
        @SuppressWarnings("unchecked")
        T[] aux = (T[]) new Object[list.size()];
        mergeSort(list, aux, 0, list.size()-1, cmp);
    }

    private static <T> void mergeSort(CustomArrayList<T> a, T[] aux, int lo, int hi, Comparator<T> cmp) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, aux, lo, mid, cmp);
        mergeSort(a, aux, mid+1, hi, cmp);
        // copy
        for (int k = lo; k <= hi; k++) aux[k] = a.get(k);
        int i = lo, j = mid+1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) a.set(k, aux[j++]);
            else if (j > hi) a.set(k, aux[i++]);
            else if (cmp.compare(aux[j], aux[i]) < 0) a.set(k, aux[j++]);
            else a.set(k, aux[i++]);
        }
    }

    public static <T> void quickSort(CustomArrayList<T> list, Comparator<T> cmp) {
        quickSort(list, 0, list.size()-1, cmp);
    }

    private static <T> void quickSort(CustomArrayList<T> a, int lo, int hi, Comparator<T> cmp) {
        if (lo >= hi) return;
        int p = partition(a, lo, hi, cmp);
        quickSort(a, lo, p-1, cmp);
        quickSort(a, p+1, hi, cmp);
    }

    private static <T> int partition(CustomArrayList<T> a, int lo, int hi, Comparator<T> cmp) {
        // median-of-three
        int mid = (lo + hi) >>> 1;
        T x = a.get(hi);
        if (cmp.compare(a.get(lo), a.get(mid)) > 0) swap(a, lo, mid);
        if (cmp.compare(a.get(lo), a.get(hi)) > 0) swap(a, lo, hi);
        if (cmp.compare(a.get(mid), a.get(hi)) > 0) swap(a, mid, hi);
        T pivot = a.get(hi);
        int i = lo;
        for (int j = lo; j < hi; j++) {
            if (cmp.compare(a.get(j), pivot) <= 0) {
                swap(a, i, j); i++;
            }
        }
        swap(a, i, hi);
        return i;
    }

    private static <T> void swap(CustomArrayList<T> a, int i, int j) {
        T ai = a.get(i), aj = a.get(j);
        a.set(i, aj); a.set(j, ai);
    }
}
