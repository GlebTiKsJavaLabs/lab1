package com.glebtik.lab1;

import java.util.ArrayList;
import java.util.List;

public class App {
    public static void main(String[] args) throws InterruptedException {
        final int queueCapacity = 10;
        final int users = 3;
        final int printers = 2;
        final int jobsPerUser = 12;
        final int maxPagesPerJob = 5;
        final long userDelayMinMs = 10;
        final long userDelayMaxMs = 50;
        final long perPageMillis = 20;

        PrintQueue queue = new PrintQueue(queueCapacity);

        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= printers; i++) {
            Thread t = new Thread(new PrinterWorker("P-" + i, queue, perPageMillis), "printer-" + i);
            t.start();
            threads.add(t);
        }

        List<Thread> producers = new ArrayList<>();
        for (int i = 1; i <= users; i++) {
            Thread t = new Thread(new UserProducer("U-" + i, queue, jobsPerUser, maxPagesPerJob, userDelayMinMs, userDelayMaxMs), "user-" + i);
            t.start();
            producers.add(t);
            threads.add(t);
        }

        for (Thread t : producers) t.join();

        queue.close();

        for (Thread t : threads) {
            if (t.getName().startsWith("printer-")) t.join();
        }

        System.out.printf("Max observed queue size: %d (capacity=%d)%n", queue.getMaxObservedSize(), queueCapacity);
    }
}
