package com.example.assignment;

import com.example.assignment.util.Event;
import com.example.assignment.util.EventAggregator;
import com.example.assignment.util.EventStats;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class EventAggregatorTest {

    // 1️⃣ Empty input
    @Test
    void shouldReturnEmptyResultForEmptyStream() {
        Map<String, EventStats> result =
                EventAggregator.aggregate(Stream.empty(), false);

        assertTrue(result.isEmpty());
    }

    // 2️⃣ Single valid event
    @Test
    void shouldAggregateSingleEventCorrectly() {
        Event event = new Event("A", 1000L, 10.0);

        Map<String, EventStats> result =
                EventAggregator.aggregate(Stream.of(event), false);

        EventStats stats = result.get("A");

        assertEquals(1, stats.count());
        assertEquals(1000L, stats.minTimestamp());
        assertEquals(1000L, stats.maxTimestamp());
        assertEquals(10.0, stats.average());
    }

    // 3️⃣ Multiple events for same ID
    @Test
    void shouldAggregateMultipleEventsForSameId() {
        Stream<Event> events = Stream.of(
                new Event("A", 1000L, 10.0),
                new Event("A", 2000L, 20.0),
                new Event("A", 3000L, 30.0)
        );

        EventStats stats =
                EventAggregator.aggregate(events, true).get("A");

        assertEquals(3, stats.count());
        assertEquals(1000L, stats.minTimestamp());
        assertEquals(3000L, stats.maxTimestamp());
        assertEquals(20.0, stats.average());
    }

    // 4️⃣ Events with different IDs
    @Test
    void shouldAggregateEventsByIdSeparately() {
        Stream<Event> events = Stream.of(
                new Event("A", 1000L, 10.0),
                new Event("B", 2000L, 20.0)
        );

        Map<String, EventStats> result =
                EventAggregator.aggregate(events, true);

        assertEquals(2, result.size());
        assertEquals(10.0, result.get("A").average());
        assertEquals(20.0, result.get("B").average());
    }

    // 5️⃣ Duplicate events (same id + timestamp)
    @Test
    void shouldIgnoreDuplicateEvents() {
        Event e1 = new Event("A", 1000L, 10.0);
        Event e2 = new Event("A", 1000L, 99.0); // duplicate

        Map<String, EventStats> result =
                EventAggregator.aggregate(Stream.of(e1, e2), true);

        EventStats stats = result.get("A");

        assertEquals(1, stats.count());
        assertEquals(10.0, stats.average());
    }

    // 6️⃣ Invalid events (negative / NaN)
    @Test
    void shouldDiscardInvalidEvents() {
        Stream<Event> events = Stream.of(
                new Event("A", 1000L, 10.0),
                new Event("A", 2000L, -5.0),        // invalid
                new Event("A", 3000L, Double.NaN)  // invalid
        );

        EventStats stats =
                EventAggregator.aggregate(events, false).get("A");

        assertEquals(1, stats.count());
        assertEquals(10.0, stats.average());
    }

    // 7️⃣ Out-of-order timestamps
    @Test
    void shouldHandleOutOfOrderTimestamps() {
        Stream<Event> events = Stream.of(
                new Event("A", 3000L, 30.0),
                new Event("A", 1000L, 10.0),
                new Event("A", 2000L, 20.0)
        );

        EventStats stats =
                EventAggregator.aggregate(events, true).get("A");

        assertEquals(3, stats.count());
        assertEquals(1000L, stats.minTimestamp());
        assertEquals(3000L, stats.maxTimestamp());
        assertEquals(20.0, stats.average());
    }

    // 8️⃣ Parallel execution safety
    @Test
    void shouldWorkCorrectlyInParallel() {
        Stream<Event> events =
                Stream.generate(() -> new Event("A", System.nanoTime(), 1.0))
                        .limit(10_000);

        EventStats stats =
                EventAggregator.aggregate(events, true).get("A");

        assertEquals(10_000, stats.count());
        assertEquals(1.0, stats.average());
    }
}
