package com.adomlogistics.ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class CustomArrayList<T> implements Iterable<T> {
    private Object[] data;
    private int size;

    public CustomArrayList() {
        this(10);
    }

    public CustomArrayList(int capacity) {
        data = new Object[Math.max(1, capacity)];
        size = 0;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    public void add(T value) {
        ensureCapacity(size + 1);
        data[size++] = value;
    }

    public void add(int index, T value) {
        rangeCheckForAdd(index);
        ensureCapacity(size + 1);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = value;
        size++;
    }

    public T get(int index) {
        rangeCheck(index);
        @SuppressWarnings("unchecked")
        T v = (T) data[index];
        return v;
    }

    public T set(int index, T value) {
        rangeCheck(index);
        @SuppressWarnings("unchecked")
        T old = (T) data[index];
        data[index] = value;
        return old;
    }

    public T remove(int index) {
        rangeCheck(index);
        @SuppressWarnings("unchecked")
        T old = (T) data[index];
        int moved = size - index - 1;
        if (moved > 0) {
            System.arraycopy(data, index + 1, data, index, moved);
        }
        data[--size] = null;
        return old;
    }

    public boolean removeValue(T value) {
        for (int i = 0; i < size; i++) {
            if ((value == null && data[i] == null) || (value != null && value.equals(data[i]))) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    public T[] toArray(T[] a) {
        if (a.length < size) {
            @SuppressWarnings("unchecked")
            T[] arr = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
            System.arraycopy(data, 0, arr, 0, size);
            return arr;
        }
        System.arraycopy(data, 0, a, 0, size);
        if (a.length > size) a[size] = null;
        return a;
    }

    public Object[] toArray() {
        Object[] arr = new Object[size];
        System.arraycopy(data, 0, arr, 0, size);
        return arr;
    }

    private void ensureCapacity(int min) {
        if (min <= data.length) return;
        int newCap = Math.max(min, data.length + (data.length >> 1) + 1);
        Object[] newArr = new Object[newCap];
        System.arraycopy(data, 0, newArr, 0, size);
        data = newArr;
    }

    private void rangeCheck(int idx) {
        if (idx < 0 || idx >= size) throw new IndexOutOfBoundsException("Index " + idx + " size " + size);
    }
    private void rangeCheckForAdd(int idx) {
        if (idx < 0 || idx > size) throw new IndexOutOfBoundsException("Index " + idx + " size " + size);
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            int p = 0;
            @Override public boolean hasNext() { return p < size; }
            @Override public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                @SuppressWarnings("unchecked")
                T v = (T) data[p++];
                return v;
            }
        };
    }
}
