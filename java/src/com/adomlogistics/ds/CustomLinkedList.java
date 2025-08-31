package com.adomlogistics.ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class CustomLinkedList<T> implements Iterable<T> {
    private static class Node<T> {
        T v; Node<T> next;
        Node(T v) { this.v = v; }
    }
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addFirst(T v) {
        Node<T> n = new Node<>(v);
        n.next = head;
        head = n;
        if (tail == null) tail = n;
        size++;
    }

    public void addLast(T v) {
        Node<T> n = new Node<>(v);
        if (tail == null) {
            head = tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
    }

    public T removeFirst() {
        if (head == null) throw new NoSuchElementException();
        T v = head.v;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return v;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            Node<T> p = head;
            @Override public boolean hasNext() { return p != null; }
            @Override public T next() {
                if (p == null) throw new NoSuchElementException();
                T v = p.v;
                p = p.next;
                return v;
            }
        };
    }
}
