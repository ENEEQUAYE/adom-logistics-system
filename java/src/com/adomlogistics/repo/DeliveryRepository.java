package com.adomlogistics.repo;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.ds.CustomHashMap;
import com.adomlogistics.ds.CustomQueue;
import com.adomlogistics.model.Delivery;

public class DeliveryRepository {
    private final CustomHashMap<String, Delivery> byId = new CustomHashMap<>();
    private final CustomQueue<Delivery> queue = new CustomQueue<>();

    public void enqueue(Delivery d) {
        byId.put(d.packageId, d);
        queue.enqueue(d);
    }
    public Delivery dequeue() {
        if (queue.isEmpty()) return null;
        Delivery d = queue.dequeue();
        return d;
    }
    public Delivery get(String id) { return byId.get(id); }

    public CustomArrayList<Delivery> allDeliveries() {
        CustomArrayList<Delivery> list = new CustomArrayList<>();
        byId.forEach((k, v) -> list.add(v));
        return list;
    }
}
