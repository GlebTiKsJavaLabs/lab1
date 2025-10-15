package com.glebtik.lab1;

public record PrinterWorker(String printerName, PrintQueue queue, long perPageMillis) implements Runnable {

    @Override
    public void run() {
        try {
            while (true) {
                PrintJob job = queue.take();
                if (job == null) {
                    System.out.printf("[Printer:%s] shutdown%n", printerName);
                    return;
                }
                System.out.printf("[Printer:%s] started %s%n", printerName, job);
                for (int p = 1; p <= job.getPages(); p++) {
                    Thread.sleep(perPageMillis);
                }
                System.out.printf("[Printer:%s] finished %s%n", printerName, job);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.printf("[Printer:%s] interrupted%n", printerName);
        }
    }
}