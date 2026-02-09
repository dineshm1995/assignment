package com.example.assignment.util;

public record EventStats(
        String id,
        long count,
        long minTimestamp,
        long maxTimestamp,
        double average
) {}

