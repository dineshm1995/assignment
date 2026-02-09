package com.example.assignment.controller;


import com.example.assignment.dto.EventRequest;
import com.example.assignment.service.EventProcessingService;
import com.example.assignment.util.Event;
import com.example.assignment.util.EventStats;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventProcessingService service;

    public EventController(EventProcessingService service) {
        this.service = service;
    }

    @PostMapping("/aggregate")
    public Map<String, EventStats> aggregate(@RequestBody List<EventRequest> requests) {

        // Convert DTO → domain stream
        Stream<Event> eventStream = requests.stream()
                .map(r -> new Event(r.id(), r.timestamp(), r.value()));

        return service.processEvents(eventStream);
    }


}
