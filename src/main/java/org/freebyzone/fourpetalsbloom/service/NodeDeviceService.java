package org.freebyzone.fourpetalsbloom.service;

import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleState;
import org.freebyzone.fourpetalsbloom.device.DeviceMessage;
import org.springframework.stereotype.Service;

/**
 * Single entry point for every device / GPS message coming from a 4 petal flower node.
 * The flower node records the sighting, then the vehicle actor is created on the first
 * message and only moved to the new node on the following ones.
 */
@Service
public class NodeDeviceService {

    private final FlowerControlService flowerControlService;
    private final VehicleControlService vehicleControlService;

    public NodeDeviceService(FlowerControlService flowerControlService, VehicleControlService vehicleControlService) {
        this.flowerControlService = flowerControlService;
        this.vehicleControlService = vehicleControlService;
    }

    public VehicleState receive(DeviceMessage message) {
        flowerControlService.reportVehicleDetected(message);
        return vehicleControlService.trackAtFlower(message);
    }
}
