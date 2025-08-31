package com.adomlogistics.util;

import com.adomlogistics.ds.CustomArrayList;

import java.util.Comparator;

public class BinarySearch {
    public static <T> int indexOf(CustomArrayList<T> list, T key, Comparator<T> cmp) {
        int lo = 0, hi = list.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = cmp.compare(list.get(mid), key);
            if (c == 0) return mid;
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }
}
