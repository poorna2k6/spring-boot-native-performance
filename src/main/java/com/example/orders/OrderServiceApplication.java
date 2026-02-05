package com.example.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class OrderServiceApplication {

    public static void main(String[] args) {
        long startTime = System.currentTimeMillis();
        
        SpringApplication.run(OrderServiceApplication.class, args);
        
        long endTime = System.currentTimeMillis();
        long startupTime = endTime - startTime;
        
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("  Application Started Successfully");
        System.out.println("  Startup Time: " + startupTime + "ms");
        System.out.println("  Memory Usage: " + getMemoryUsage());
        System.out.println("  Virtual Threads: Enabled");
        System.out.println("═══════════════════════════════════════════════════════");
    }
    
    private static String getMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        return usedMemory + " MB";
    }
}
