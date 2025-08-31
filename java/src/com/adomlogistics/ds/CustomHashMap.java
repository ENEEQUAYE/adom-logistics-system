package com.adomlogistics.ds;

import java.util.Objects;

public class CustomHashMap<K, V> {
    private static class Entry<K, V> {
        final K key; V value; Entry<K, V> next;
        Entry(K k, V v) { this.key = k; this.value = v; }
    }
    private Entry<K, V>[] buckets;
    private int size;
    private static final float LOAD = 0.75f;

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        buckets = (Entry<K, V>[]) new Entry[16];
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    private int idx(Object key, int cap) {
        return (key == null ? 0 : (key.hashCode() & 0x7fffffff)) % cap;
    }

    public V get(K key) {
        int i = idx(key, buckets.length);
        Entry<K, V> e = buckets[i];
        while (e != null) {
            if (Objects.equals(e.key, key)) return e.value;
            e = e.next;
        }
        return null;
    }

    public V put(K key, V value) {
        if ((size + 1f) / buckets.length > LOAD) resize(buckets.length * 2);
        int i = idx(key, buckets.length);
        Entry<K, V> e = buckets[i];
        while (e != null) {
            if (Objects.equals(e.key, key)) {
                V old = e.value; e.value = value; return old;
            }
            e = e.next;
        }
        Entry<K, V> ne = new Entry<>(key, value);
        ne.next = buckets[i];
        buckets[i] = ne;
        size++;
        return null;
    }

    public V remove(K key) {
        int i = idx(key, buckets.length);
        Entry<K, V> e = buckets[i], prev = null;
        while (e != null) {
            if (Objects.equals(e.key, key)) {
                if (prev == null) buckets[i] = e.next;
                else prev.next = e.next;
                size--;
                return e.value;
            }
            prev = e; e = e.next;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCap) {
        Entry<K, V>[] newBuckets = (Entry<K, V>[]) new Entry[newCap];
        for (Entry<K, V> head : buckets) {
            Entry<K, V> e = head;
            while (e != null) {
                Entry<K, V> next = e.next;
                int i = idx(e.key, newCap);
                e.next = newBuckets[i];
                newBuckets[i] = e;
                e = next;
            }
        }
        buckets = newBuckets;
    }

    public interface Visitor<K, V> { void visit(K k, V v); }

    public void forEach(Visitor<K, V> v) {
        for (Entry<K, V> head : buckets) {
            Entry<K, V> e = head;
            while (e != null) { v.visit(e.key, e.value); e = e.next; }
        }
    }
}
