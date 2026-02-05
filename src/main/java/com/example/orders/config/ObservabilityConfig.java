package com.example.orders.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.management.ManagementFactory;
import java.util.Arrays;

/**
 * Observability configuration for metrics and monitoring.
 * 
 * Tracks key performance indicators:
 * - Startup time
 * - Memory usage
 * - Virtual thread count
 * - Request throughput and latency
 */
@Configuration
public class ObservabilityConfig {

    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config().commonTags(
            Arrays.asList(
                Tag.of("application", "order-service"),
                Tag.of("environment", "benchmark")
            )
        );
    }

    @Bean
    public JvmMemoryMetrics jvmMemoryMetrics() {
        return new JvmMemoryMetrics();
    }

    @Bean
    public ProcessorMetrics processorMetrics() {
        return new ProcessorMetrics();
    }

    /**
     * Custom metrics for application performance tracking.
     */
    @Bean
    public ApplicationMetrics applicationMetrics(MeterRegistry registry) {
        return new ApplicationMetrics(registry);
    }

    public static class ApplicationMetrics {
        private final MeterRegistry registry;

        public ApplicationMetrics(MeterRegistry registry) {
            this.registry = registry;
            
            // Track startup time
            long startupTime = ManagementFactory.getRuntimeMXBean().getUptime();
            registry.gauge("app.startup.time.ms", startupTime);
            
            // Track memory usage
            Runtime runtime = Runtime.getRuntime();
            long usedMemory = (runtime.totalMemory() - runtime.freeMemory());
            registry.gauge("app.memory.used.bytes", usedMemory);
            
            // Track virtual thread count
            registry.gauge("virtual.threads.count", this, metrics -> 
                Thread.getAllStackTraces().keySet().stream()
                    .filter(Thread::isVirtual)
                    .count()
            );
        }
    }
}
