package com.glebtik.lab1;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestReporter;

public class PrintQueueTest {

    @Test
    void submitAndTake_roundTrip(TestInfo info, TestReporter reporter) throws Exception {
        reporter.publishEntry("start", info.getDisplayName());
        PrintQueue q = new PrintQueue(2);
        PrintJob job = new PrintJob("Alice", 3);

        Thread producer = new Thread(() -> {
            try {
                q.submit(job);
            } catch (InterruptedException ignored) {
            }
        });

        final CountDownLatch got = new CountDownLatch(1);
        final List<PrintJob> taken = new ArrayList<>(1);
        Thread consumer = new Thread(() -> {
            try {
                PrintJob j = q.take();
                taken.add(j);
                got.countDown();
            } catch (InterruptedException ignored) {
            }
        });

        consumer.start();
        producer.start();
        producer.join();
        got.await();
        q.close();
        consumer.join();

        reporter.publishEntry("taken", taken.getFirst().toString());
        reporter.publishEntry("maxObservedSize", String.valueOf(q.getMaxObservedSize()));
        assertEquals(job, taken.getFirst());
        assertTrue(q.getMaxObservedSize() <= 2);
    }

    @Test
    void capacityIsRespectedUnderLoad(TestInfo info, TestReporter reporter) throws Exception {
        reporter.publishEntry("start", info.getDisplayName());
        final int cap = 3;
        final PrintQueue q = new PrintQueue(cap);

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 30; i++) {
                    PrintJob j = q.take();
                    if (j == null) return;
                    Thread.sleep(5);
                }
            } catch (InterruptedException ignored) {
            }
        });

        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < 30; i++) {
                    q.submit(new PrintJob("U", 1));
                }
            } catch (InterruptedException ignored) {
            }
        });

        consumer.start();
        producer.start();
        producer.join();
        q.close();
        consumer.join();

        reporter.publishEntry("capacity", String.valueOf(cap));
        reporter.publishEntry("maxObservedSize", String.valueOf(q.getMaxObservedSize()));
        assertTrue(q.getMaxObservedSize() <= cap, "Queue size should never exceed capacity");
    }
}
