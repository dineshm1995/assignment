package com.example.assignment.util;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

public final class EventAggregator {

    private EventAggregator() {}

    public static Map<String, EventStats> aggregate(Stream<Event> events, boolean parallel) {

        Stream<Event> stream = parallel ? events.parallel() : events;

        ConcurrentMap<String, StatsAccumulator> statsById = new ConcurrentHashMap<>();

        // Deduplication: (id + timestamp)
        Set<String> seen = ConcurrentHashMap.newKeySet();

        stream
                .filter(EventAggregator::isValid)
                .filter(e -> seen.add(dedupKey(e)))
                .forEach(event -> {
                    statsById
                            .computeIfAbsent(event.id(), id -> new StatsAccumulator())
                            .add(event.timestamp(), event.value());
                });

        return statsById.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        e -> e.getValue().toResult(e.getKey())
                ));
    }

    private static boolean isValid(Event e) {
        return e.id() != null
                && !Double.isNaN(e.value())
                && e.value() >= 0;
    }

    private static String dedupKey(Event e) {
        return e.id() + "#" + e.timestamp();
    }
}


