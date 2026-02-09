package com.example.assignment.dto;

public record EventRequest(
        String id,
        long timestamp,
        double value
) {}
