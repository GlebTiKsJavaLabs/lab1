package com.glebtik.lab1;


import java.util.ArrayList;
import java.util.List;

public class AppUnsafe {
    public static void main(String[] args) throws InterruptedException {
        final int queueCapacity = 5;
        final int users = 4;
        final int printers = 3;
        final int jobsPerUser = 50;

        UnsafePrintQueue queue = new UnsafePrintQueue(queueCapacity);
        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= printers; i++) {
            Thread t = getThread(queue, i);
            threads.add(t);
        }

        for (int i = 1; i <= users; i++) {
            String user = "UU-" + i;
            Thread t = new Thread(() -> {
                for (int k = 0; k < jobsPerUser; k++) {
                    queue.submit(new PrintJob(user, 1));
                    try {
                        Thread.sleep(0, 500_000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "unsafe-user-" + i);
            t.start();
            threads.add(t);
        }

        Thread.sleep(2_000);
        for (Thread t : threads) t.interrupt();
        for (Thread t : threads) t.join();

        System.out.println("UNSAFE run finished");
    }

    private static Thread getThread(UnsafePrintQueue queue, int i) {
        Thread t = new Thread(() -> {
            try {
                while (true) {
                    PrintJob j = queue.take();
                    if (j != null) {
                        Thread.sleep(1);
                    } else {
                        Thread.yield();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "unsafe-printer-" + i);
        t.start();
        return t;
    }
}