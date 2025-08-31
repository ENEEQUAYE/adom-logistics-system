package com.adomlogistics.ds;

import java.util.NoSuchElementException;

public class CustomStack<T> {
    private final CustomArrayList<T> list = new CustomArrayList<>();
    public void push(T v) { list.add(v); }
    public T pop() {
        if (isEmpty()) throw new NoSuchElementException("Stack empty");
        return list.remove(list.size()-1);
    }
    public T peek() {
        if (isEmpty()) throw new NoSuchElementException("Stack empty");
        return list.get(list.size()-1);
    }
    public boolean isEmpty() { return list.size() == 0; }
    public int size() { return list.size(); }
}
