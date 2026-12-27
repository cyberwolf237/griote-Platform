package com.grioteproject.platform.shared.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import java.time.Clock;
import java.util.concurrent.atomic.AtomicReference;

/** Records the last success timestamp and execution duration of a scheduled job. */
public final class JobMetrics {

    private final MeterRegistry registry;
    private final Clock clock;
    private final AtomicReference<Double> lastSuccessSeconds = new AtomicReference<>(0.0);
    private final Timer duration;

    public JobMetrics(MeterRegistry registry, Clock clock, String job) {
        this.registry = registry;
        this.clock = clock;
        Gauge.builder("griote.job.last.success.timestamp", lastSuccessSeconds, AtomicReference::get)
                .tag("job", job)
                .baseUnit("seconds")
                .register(registry);
        this.duration = Timer.builder("griote.job.duration")
                .tag("job", job)
                .register(registry);
    }

    public Timer.Sample start() {
        return Timer.start(registry);
    }

    public void recordSuccess() {
        lastSuccessSeconds.set(clock.instant().toEpochMilli() / 1000.0);
    }

    public void stop(Timer.Sample sample) {
        sample.stop(duration);
    }
}
