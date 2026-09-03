package org.freebyzone.fourpetalsbloom.actor.vehicle;

import java.time.Instant;
import java.util.List;

public record VehicleState(
        String vehicleId,
        VehicleType type,
        VehicleStatus status,
        String entryFlowerId,
        String currentFlowerId,
        String currentPetalId,
        List<String> visitedFlowerIds,
        Instant lastSeenAt
) {
}
