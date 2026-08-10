package com.sentinelnet.detection;

public class SynRecord {

    private int count;
    private long windowStart;

    public SynRecord() {
        count = 0;
        windowStart = System.currentTimeMillis();
    }

    public int getCount() {
        return count;
    }

    public void increment() {
        count++;
    }

    public void reset() {
        count = 0;
        windowStart = System.currentTimeMillis();
    }

    public long getWindowStart() {
        return windowStart;
    }
}
