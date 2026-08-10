package com.sentinelnet.detection;

import java.util.concurrent.ConcurrentHashMap;

public class SynFloodDetector {

    private static final int THRESHOLD = 20;
    private static final long WINDOW = 10000;

    private final ConcurrentHashMap<String, SynRecord> table =
            new ConcurrentHashMap<>();

    public boolean detect(String sourceIp) {

        long now = System.currentTimeMillis();

        SynRecord record =
                table.computeIfAbsent(sourceIp,
                        ip -> new SynRecord());

        if (now - record.getWindowStart() > WINDOW) {
            record.reset();
        }

        record.increment();

        return record.getCount() >= THRESHOLD;
    }
}
