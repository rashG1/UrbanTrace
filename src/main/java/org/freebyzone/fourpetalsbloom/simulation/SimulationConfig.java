package org.freebyzone.fourpetalsbloom.simulation;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "simulation")
public class SimulationConfig {

    private boolean autoStart = false;
    /** How long one simulation run lasts, e.g. 1 minute or 60 minutes. */
    private long durationMinutes = 1;
    /** How often a node device reports a vehicle. */
    private long messageIntervalMs = 1000;
    private int maxVehicles = 50;

    public boolean isAutoStart() {
        return autoStart;
    }

    public void setAutoStart(boolean autoStart) {
        this.autoStart = autoStart;
    }

    public long getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(long durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public long getMessageIntervalMs() {
        return messageIntervalMs;
    }

    public void setMessageIntervalMs(long messageIntervalMs) {
        this.messageIntervalMs = messageIntervalMs;
    }

    public int getMaxVehicles() {
        return maxVehicles;
    }

    public void setMaxVehicles(int maxVehicles) {
        this.maxVehicles = maxVehicles;
    }
}
