package org.freebyzone.fourpetalsbloom.simulation;

import java.time.Instant;

public record SimulationStatus(
        boolean running,
        long durationMinutes,
        Instant startedAt,
        Instant endsAt,
        int messagesSent,
        int vehiclesOnRoad
) {
}
