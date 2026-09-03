package org.freebyzone.fourpetalsbloom.device;

import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;

import java.time.Instant;

/**
 * What a node device sitting on a 4 petal flower sends when it detects a vehicle,
 * the same shape a real GPS / roadside reader would push to us.
 */
public record DeviceMessage(
        String deviceId,
        String flowerId,
        String petalId,
        String vehicleId,
        VehicleType type,
        Instant detectedAt
) {

    public static DeviceMessage at(String flowerId, String petalId, String vehicleId, VehicleType type) {
        return new DeviceMessage("dev-" + flowerId, flowerId, petalId, vehicleId, type, Instant.now());
    }
}
