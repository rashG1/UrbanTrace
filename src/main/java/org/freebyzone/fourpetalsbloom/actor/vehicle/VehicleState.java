package org.freebyzone.fourpetalsbloom.actor.vehicle;

public record VehicleState(
        String vehicleId,
        VehicleType type,
        VehicleStatus status,
        String currentFlowerId,
        String destinationFlowerId
) {
}
