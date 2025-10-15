package com.glebtik.lab1;

import java.util.Random;

public class UserProducer implements Runnable {
    private final String userName;
    private final PrintQueue queue;
    private final int jobsToSubmit;
    private final int maxPages;
    private final long delayMillisMin;
    private final long delayMillisMax;
    private final Random rnd = new Random();

    public UserProducer(String userName, PrintQueue queue, int jobsToSubmit, int maxPages, long delayMillisMin, long delayMillisMax) {
        this.userName = userName;
        this.queue = queue;
        this.jobsToSubmit = jobsToSubmit;
        this.maxPages = maxPages;
        this.delayMillisMin = delayMillisMin;
        this.delayMillisMax = delayMillisMax;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < jobsToSubmit; i++) {
                int pages = 1 + rnd.nextInt(Math.max(1, maxPages));
                PrintJob job = new PrintJob(userName, pages);
                queue.submit(job);
                System.out.printf("[%s] submitted %s%n", userName, job);
                sleepJitter();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.printf("[Producer:%s] interrupted%n", userName);
        }
    }

    private void sleepJitter() throws InterruptedException {
        long span = Math.max(0, delayMillisMax - delayMillisMin);
        long pause = delayMillisMin + (span > 0 ? rnd.nextInt((int) span) : 0);
        Thread.sleep(pause);
    }
}