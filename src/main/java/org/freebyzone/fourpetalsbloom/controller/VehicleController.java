package org.freebyzone.fourpetalsbloom.controller;

import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;
import org.freebyzone.fourpetalsbloom.device.DeviceMessage;
import org.freebyzone.fourpetalsbloom.dto.request.BlockVehicleRequest;
import org.freebyzone.fourpetalsbloom.dto.request.DeviceMessageRequest;
import org.freebyzone.fourpetalsbloom.dto.response.VehicleResponse;
import org.freebyzone.fourpetalsbloom.service.NodeDeviceService;
import org.freebyzone.fourpetalsbloom.service.VehicleControlService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final NodeDeviceService nodeDeviceService;
    private final VehicleControlService vehicleControlService;

    public VehicleController(NodeDeviceService nodeDeviceService, VehicleControlService vehicleControlService) {
        this.nodeDeviceService = nodeDeviceService;
        this.vehicleControlService = vehicleControlService;
    }

    /** Same path the simulation uses, so you can push one reading by hand. */
    @PostMapping("/device-message")
    public VehicleResponse deviceMessage(@RequestBody DeviceMessageRequest request) {
        VehicleType type = VehicleType.valueOf(request.type().toUpperCase(Locale.ROOT));
        DeviceMessage message = DeviceMessage.at(request.flowerId(), request.petalId(), request.vehicleId(), type);
        return VehicleResponse.from(nodeDeviceService.receive(message));
    }

    @GetMapping
    public List<VehicleResponse> allVehicles() {
        return vehicleControlService.allVehicleStates().stream()
                .map(VehicleResponse::from)
                .toList();
    }

    @GetMapping("/{vehicleId}")
    public VehicleResponse vehicle(@PathVariable String vehicleId) {
        return VehicleResponse.from(vehicleControlService.vehicleState(vehicleId));
    }

    @PostMapping("/{vehicleId}/block")
    public VehicleResponse block(@PathVariable String vehicleId, @RequestBody BlockVehicleRequest request) {
        vehicleControlService.blockVehicle(vehicleId, request.reason());
        return VehicleResponse.from(vehicleControlService.vehicleState(vehicleId));
    }

    @PostMapping("/{vehicleId}/unblock")
    public VehicleResponse unblock(@PathVariable String vehicleId) {
        vehicleControlService.unblockVehicle(vehicleId);
        return VehicleResponse.from(vehicleControlService.vehicleState(vehicleId));
    }
}
