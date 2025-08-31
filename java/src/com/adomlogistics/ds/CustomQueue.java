package com.adomlogistics.ds;

import java.util.NoSuchElementException;

public class CustomQueue<T> {
    private final CustomLinkedList<T> list = new CustomLinkedList<>();

    public void enqueue(T v) { list.addLast(v); }
    public T dequeue() {
        if (isEmpty()) throw new NoSuchElementException("Queue empty");
        return list.removeFirst();
    }
    public T peek() {
        for (T v : list) return v;
        throw new NoSuchElementException("Queue empty");
    }
    public boolean isEmpty() { return list.isEmpty(); }
    public int size() { return list.size(); }
    public Iterable<T> iterable() { return list; }
}
