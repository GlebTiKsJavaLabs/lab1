package com.glebtik.lab1;

import java.util.LinkedList;
import java.util.List;

public class UnsafePrintQueue {
    private final List<PrintJob> list = new LinkedList<>();
    private final int capacity;

    public UnsafePrintQueue(int capacity) {
        this.capacity = capacity;
    }

    public void submit(PrintJob job) {
        if (list.size() >= capacity) {
            list.removeFirst();
        }
        list.add(job);
    }

    public PrintJob take() {
        if (list.isEmpty()) return null;
        return list.removeFirst();
    }
}