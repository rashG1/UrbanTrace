package org.freebyzone.fourpetalsbloom.simulation;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "simulation")
public class SimulationConfig {

    private boolean autoStart = false;
    private long vehicleSpawnIntervalMs = 5000;
    private int maxVehicles = 50;

    public boolean isAutoStart() {
        return autoStart;
    }

    public void setAutoStart(boolean autoStart) {
        this.autoStart = autoStart;
    }

    public long getVehicleSpawnIntervalMs() {
        return vehicleSpawnIntervalMs;
    }

    public void setVehicleSpawnIntervalMs(long vehicleSpawnIntervalMs) {
        this.vehicleSpawnIntervalMs = vehicleSpawnIntervalMs;
    }

    public int getMaxVehicles() {
        return maxVehicles;
    }

    public void setMaxVehicles(int maxVehicles) {
        this.maxVehicles = maxVehicles;
    }
}
