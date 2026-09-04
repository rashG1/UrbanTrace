package org.freebyzone.fourpetalsbloom.dto.request;

/** A device / GPS reading pushed by the node sitting on a flower. */
public record DeviceMessageRequest(String flowerId, String petalId, String vehicleId, String type) {
}
