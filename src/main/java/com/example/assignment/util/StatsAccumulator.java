package com.example.assignment.util;

import java.util.concurrent.atomic.*;

final class StatsAccumulator {

    private final LongAdder count = new LongAdder();
    private final DoubleAdder sum = new DoubleAdder();
    private final AtomicLong minTimestamp = new AtomicLong(Long.MAX_VALUE);
    private final AtomicLong maxTimestamp = new AtomicLong(Long.MIN_VALUE);

    void add(long timestamp, double value) {
        count.increment();
        sum.add(value);

        minTimestamp.accumulateAndGet(timestamp, Math::min);
        maxTimestamp.accumulateAndGet(timestamp, Math::max);
    }

    EventStats toResult(String id) {
        long c = count.sum();
        if (c == 0) {
            return new EventStats(id, 0, 0, 0, 0);
        }
        return new EventStats(
                id,
                c,
                minTimestamp.get(),
                maxTimestamp.get(),
                sum.sum() / c
        );
    }
}

