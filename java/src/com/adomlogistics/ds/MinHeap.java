package com.adomlogistics.ds;

import java.util.Comparator;
import java.util.NoSuchElementException;

public class MinHeap<T> {
    private final CustomArrayList<T> arr = new CustomArrayList<>();
    private final Comparator<T> cmp;

    public MinHeap(Comparator<T> cmp) { this.cmp = cmp; }
    public int size() { return arr.size(); }
    public boolean isEmpty() { return arr.size() == 0; }

    public void push(T v) {
        arr.add(v);
        siftUp(arr.size()-1);
    }

    public T peek() {
        if (isEmpty()) throw new NoSuchElementException("Heap empty");
        return arr.get(0);
    }

    public T pop() {
        if (isEmpty()) throw new NoSuchElementException("Heap empty");
        T top = arr.get(0);
        T last = arr.remove(arr.size()-1);
        if (!isEmpty()) {
            arr.set(0, last);
            siftDown(0);
        }
        return top;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (cmp.compare(arr.get(i), arr.get(p)) >= 0) break;
            swap(i, p); i = p;
        }
    }
    private void siftDown(int i) {
        int n = arr.size();
        while (true) {
            int l = 2*i+1, r = 2*i+2, s = i;
            if (l < n && cmp.compare(arr.get(l), arr.get(s)) < 0) s = l;
            if (r < n && cmp.compare(arr.get(r), arr.get(s)) < 0) s = r;
            if (s == i) break;
            swap(i, s); i = s;
        }
    }
    private void swap(int i, int j) {
        T a = arr.get(i), b = arr.get(j);
        arr.set(i, b); arr.set(j, a);
    }
}
