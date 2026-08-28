package org.freebyzone.fourpetalsbloom.simulation;

import jakarta.annotation.PreDestroy;
import org.freebyzone.fourpetalsbloom.service.VehicleControlService;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class SimulationService {

    private final FakeVehicleGenerator fakeVehicleGenerator;
    private final VehicleControlService vehicleControlService;
    private final SimulationConfig simulationConfig;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final AtomicInteger spawnedCount = new AtomicInteger();

    private ScheduledFuture<?> scheduledTask;

    public SimulationService(FakeVehicleGenerator fakeVehicleGenerator, VehicleControlService vehicleControlService,
                              SimulationConfig simulationConfig) {
        this.fakeVehicleGenerator = fakeVehicleGenerator;
        this.vehicleControlService = vehicleControlService;
        this.simulationConfig = simulationConfig;
    }

    public synchronized void start() {
        if (isRunning()) {
            return;
        }
        scheduledTask = scheduler.scheduleAtFixedRate(this::spawnVehicleIfAllowed,
                0, simulationConfig.getVehicleSpawnIntervalMs(), TimeUnit.MILLISECONDS);
    }

    public synchronized void stop() {
        if (scheduledTask != null) {
            scheduledTask.cancel(false);
            scheduledTask = null;
        }
    }

    public synchronized boolean isRunning() {
        return scheduledTask != null && !scheduledTask.isCancelled();
    }

    private void spawnVehicleIfAllowed() {
        if (spawnedCount.get() >= simulationConfig.getMaxVehicles()) {
            stop();
            return;
        }
        FakeVehicleGenerator.GeneratedVehicle generated = fakeVehicleGenerator.generate();
        vehicleControlService.spawnVehicle(generated.type(), generated.originFlowerId(), generated.destinationFlowerId());
        spawnedCount.incrementAndGet();
    }

    @PreDestroy
    public void shutdown() {
        stop();
        scheduler.shutdownNow();
    }
}
