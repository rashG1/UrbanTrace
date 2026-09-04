package org.freebyzone.fourpetalsbloom.dto.response;

import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleState;

import java.util.List;

public record VehicleResponse(
        String vehicleId,
        String type,
        String status,
        String entryFlowerId,
        String currentFlowerId,
        String currentPetalId,
        List<String> visitedFlowerIds,
        String lastSeenAt) {

    public static VehicleResponse from(VehicleState state) {
        return new VehicleResponse(
                state.vehicleId(),
                state.type().name(),
                state.status().name(),
                state.entryFlowerId(),
                state.currentFlowerId(),
                state.currentPetalId(),
                state.visitedFlowerIds(),
                state.lastSeenAt().toString());
    }
}
