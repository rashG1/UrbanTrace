package org.freebyzone.fourpetalsbloom.simulation;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.freebyzone.fourpetalsbloom.device.DeviceMessage;
import org.freebyzone.fourpetalsbloom.service.NodeDeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs the fake city for a fixed number of minutes, pushing one device message per tick
 * into {@link NodeDeviceService} exactly like a real node device would.
 */
@Service
public class SimulationService {

    private static final Logger log = LoggerFactory.getLogger(SimulationService.class);

    private final FakeDeviceMessageGenerator generator;
    private final NodeDeviceService nodeDeviceService;
    private final SimulationConfig config;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final AtomicInteger messagesSent = new AtomicInteger();

    private ScheduledFuture<?> tickTask;
    private ScheduledFuture<?> stopTask;
    private long durationMinutes;
    private Instant startedAt;
    private Instant endsAt;

    public SimulationService(FakeDeviceMessageGenerator generator, NodeDeviceService nodeDeviceService,
                             SimulationConfig config) {
        this.generator = generator;
        this.nodeDeviceService = nodeDeviceService;
        this.config = config;
    }

    @PostConstruct
    public void autoStartIfConfigured() {
        if (config.isAutoStart()) {
            start(config.getDurationMinutes());
        }
    }

    /** Starts a run of the configured length (1 minute by default). */
    public synchronized SimulationStatus start() {
        return start(config.getDurationMinutes());
    }

    public synchronized SimulationStatus start(long minutes) {
        if (isRunning()) {
            return status();
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("Simulation duration must be at least one minute");
        }
        this.durationMinutes = minutes;
        this.startedAt = Instant.now();
        this.endsAt = startedAt.plusSeconds(minutes * 60);
        this.messagesSent.set(0);
        generator.reset();

        tickTask = scheduler.scheduleAtFixedRate(this::tick, 0, config.getMessageIntervalMs(), TimeUnit.MILLISECONDS);
        stopTask = scheduler.schedule((Runnable) this::stop, minutes, TimeUnit.MINUTES);
        log.info("Simulation started for {} minute(s), one device message every {} ms",
                minutes, config.getMessageIntervalMs());
        return status();
    }

    public synchronized SimulationStatus stop() {
        if (tickTask != null) {
            tickTask.cancel(false);
            tickTask = null;
        }
        if (stopTask != null) {
            stopTask.cancel(false);
            stopTask = null;
        }
        log.info("Simulation stopped after {} device messages", messagesSent.get());
        return status();
    }

    public synchronized boolean isRunning() {
        return tickTask != null && !tickTask.isCancelled();
    }

    public synchronized SimulationStatus status() {
        return new SimulationStatus(isRunning(), durationMinutes, startedAt, endsAt,
                messagesSent.get(), generator.vehiclesOnRoad());
    }

    private void tick() {
        try {
            DeviceMessage message = generator.next(config.getMaxVehicles());
            nodeDeviceService.receive(message);
            messagesSent.incrementAndGet();
        } catch (RuntimeException e) {
            // never let a bad tick kill the schedule
            log.warn("Skipped a simulation tick: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void shutdown() {
        stop();
        scheduler.shutdownNow();
    }
}
