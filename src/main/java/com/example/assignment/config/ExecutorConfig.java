package com.example.assignment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ForkJoinPool;

@Configuration
public class ExecutorConfig {

    @Bean
    public ForkJoinPool eventForkJoinPool() {
        return new ForkJoinPool(Runtime.getRuntime().availableProcessors());
    }
}
