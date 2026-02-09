package com.example.assignment.service;


import com.example.assignment.util.Event;
import com.example.assignment.util.EventAggregator;
import com.example.assignment.util.EventStats;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Stream;

@Service
public class EventProcessingService {

    private final ForkJoinPool pool;

    public EventProcessingService(ForkJoinPool pool) {
        this.pool = pool;
    }

    public Map<String, EventStats> processEvents(Stream<Event> stream) {
        return pool.submit(() ->
                EventAggregator.aggregate(stream, true)
        ).join();
    }


}
