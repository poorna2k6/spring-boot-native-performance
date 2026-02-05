package com.example.orders.config;

import org.apache.coyote.ProtocolHandler;
import org.springframework.boot.web.embedded.tomcat.TomcatProtocolHandlerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;

/**
 * Configuration for enabling Virtual Threads (Project Loom).
 * 
 * This configuration replaces Tomcat's default thread pool with a virtual thread executor,
 * allowing the application to handle thousands of concurrent requests efficiently.
 */
@Configuration
public class VirtualThreadConfig {

    /**
     * Configures Tomcat to use virtual threads for handling HTTP requests.
     * 
     * Virtual threads are lightweight threads managed by the JVM that enable
     * massive concurrency without the overhead of platform threads.
     * 
     * Benefits:
     * - Can handle 10,000+ concurrent requests per instance
     * - No thread pool saturation
     * - Simpler code (no reactive programming needed)
     * - Lower memory overhead
     */
    @Bean
    public TomcatProtocolHandlerCustomizer<?> virtualThreadExecutor() {
        return new TomcatProtocolHandlerCustomizer<ProtocolHandler>() {
            @Override
            public void customize(ProtocolHandler protocolHandler) {
                protocolHandler.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
                System.out.println("✓ Virtual Threads enabled for HTTP request handling");
            }
        };
    }
}
