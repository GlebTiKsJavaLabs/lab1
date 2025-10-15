package com.glebtik.lab1;

import java.util.concurrent.atomic.AtomicLong;

public final class PrintJob {
    private static final AtomicLong SEQ = new AtomicLong(1);

    private final long id;
    private final String user;
    private final int pages;
    private final long createdAt;

    public PrintJob(String user, int pages) {
        this.id = SEQ.getAndIncrement();
        this.user = user;
        this.pages = pages;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public String getUser() {
        return user;
    }

    public int getPages() {
        return pages;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "PrintJob{id=" + id + ", user='" + user + "', pages=" + pages + "}";
    }
}
