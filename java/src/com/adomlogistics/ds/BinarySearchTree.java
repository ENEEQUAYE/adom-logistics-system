package com.adomlogistics.ds;

import java.util.Comparator;

public class BinarySearchTree<T> {
    private static class Node<T> {
        T v; Node<T> l, r;
        Node(T v) { this.v = v; }
    }
    private Node<T> root;
    private final Comparator<T> cmp;

    public BinarySearchTree(Comparator<T> cmp) {
        this.cmp = cmp;
    }

    public void insert(T v) {
        root = insert(root, v);
    }

    private Node<T> insert(Node<T> n, T v) {
        if (n == null) return new Node<>(v);
        int c = cmp.compare(v, n.v);
        if (c < 0) n.l = insert(n.l, v);
        else n.r = insert(n.r, v);
        return n;
    }

    public boolean contains(T v) {
        Node<T> n = root;
        while (n != null) {
            int c = cmp.compare(v, n.v);
            if (c == 0) return true;
            n = c < 0 ? n.l : n.r;
        }
        return false;
    }

    public interface Visitor<T> { void visit(T v); }

    public void inOrder(Visitor<T> v) { inOrder(root, v); }

    private void inOrder(Node<T> n, Visitor<T> v) {
        if (n == null) return;
        inOrder(n.l, v);
        v.visit(n.v);
        inOrder(n.r, v);
    }
}
