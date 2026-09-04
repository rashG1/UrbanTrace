package org.freebyzone.fourpetalsbloom.dto.response;

import org.freebyzone.fourpetalsbloom.simulation.SimulationStatus;

public record SimulationStatusResponse(
        boolean running,
        long durationMinutes,
        String startedAt,
        String endsAt,
        int messagesSent,
        int vehiclesOnRoad) {

    public static SimulationStatusResponse from(SimulationStatus status) {
        return new SimulationStatusResponse(
                status.running(),
                status.durationMinutes(),
                status.startedAt() == null ? null : status.startedAt().toString(),
                status.endsAt() == null ? null : status.endsAt().toString(),
                status.messagesSent(),
                status.vehiclesOnRoad());
    }
}
