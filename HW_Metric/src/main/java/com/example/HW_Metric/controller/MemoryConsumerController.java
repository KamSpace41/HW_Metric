package com.example.HW_Metric.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MemoryConsumerController {

    private static final List<byte[]> MEMORY_HOG = new ArrayList<>();
    private static final int MB = 1024 * 1024;
    private static final int ALLOCATION_STEP = 50 * MB; // Выделяем по 50 МБ

    // Убрали выделение памяти при старте!
    @PostConstruct
    public void init() {
        System.out.println("Memory consumer controller initialized. Use /allocate to consume memory.");
    }

    @GetMapping("/allocate")
    public String allocate() {
        MEMORY_HOG.add(new byte[ALLOCATION_STEP]);
        long totalAllocated = (long) MEMORY_HOG.size() * ALLOCATION_STEP / MB;
        return String.format("Allocated another %d MB. Total allocated: %d MB",
                ALLOCATION_STEP / MB, totalAllocated);
    }

    @GetMapping("/status")
    public String status() {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory() / MB;
        long totalMemory = runtime.totalMemory() / MB;
        long freeMemory = runtime.freeMemory() / MB;
        long usedMemory = totalMemory - freeMemory;
        int chunks = MEMORY_HOG.size();
        long allocated = (long) chunks * ALLOCATION_STEP / MB;

        return String.format(
                "Memory status:\n" +
                        "- Max memory: %d MB\n" +
                        "- Total allocated: %d MB\n" +
                        "- Used: %d MB\n" +
                        "- Free: %d MB\n" +
                        "- Memory chunks: %d\n" +
                        "- Heap usage: %.1f%%",
                maxMemory, allocated, usedMemory, freeMemory, chunks,
                (usedMemory * 100.0 / maxMemory)
        );
    }

    @GetMapping("/clear")
    public String clear() {
        MEMORY_HOG.clear();
        System.gc(); // Подсказка для сборщика мусора
        return "Memory cleared. Use /allocate again.";
    }
}