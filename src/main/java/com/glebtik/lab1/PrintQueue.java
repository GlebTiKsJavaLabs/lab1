package com.glebtik.lab1;

import java.util.ArrayDeque;
import java.util.Deque;

public class PrintQueue {
    private final Deque<PrintJob> deque = new ArrayDeque<>();
    private final int capacity;
    private boolean closed = false;
    private int maxObservedSize = 0;

    public PrintQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.capacity = capacity;
    }

    public synchronized void submit(PrintJob job) throws InterruptedException {
        while (!closed && deque.size() >= capacity) {
            wait();
        }
        if (closed) {
            throw new IllegalStateException("Queue is closed for new jobs");
        }
        deque.addLast(job);
        if (deque.size() > maxObservedSize) maxObservedSize = deque.size();
        notifyAll();
    }

    public synchronized PrintJob take() throws InterruptedException {
        while (deque.isEmpty() && !closed) {
            wait();
        }
        if (deque.isEmpty()) {
            return null;
        }
        PrintJob job = deque.removeFirst();
        notifyAll();
        return job;
    }

    public synchronized void close() {
        closed = true;
        notifyAll();
    }

    public synchronized int size() {
        return deque.size();
    }

    public synchronized int getMaxObservedSize() {
        return maxObservedSize;
    }
}