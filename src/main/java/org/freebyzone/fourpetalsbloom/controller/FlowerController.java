package org.freebyzone.fourpetalsbloom.controller;

import org.freebyzone.fourpetalsbloom.actor.flower.FlowerDetections;
import org.freebyzone.fourpetalsbloom.dto.response.FlowerDetectionResponse;
import org.freebyzone.fourpetalsbloom.service.FlowerControlService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/flowers")
public class FlowerController {

    private final FlowerControlService flowerControlService;

    public FlowerController(FlowerControlService flowerControlService) {
        this.flowerControlService = flowerControlService;
    }

    @GetMapping("/{flowerId}")
    public String checkInfo(@PathVariable("flowerId") String flowerId) {
        return flowerControlService.checkInfo(flowerId).message();
    }

    /** What the node device on this flower has detected so far. */
    @GetMapping("/{flowerId}/detections")
    public FlowerDetectionResponse detections(@PathVariable("flowerId") String flowerId) {
        FlowerDetections detections = flowerControlService.detections(flowerId);
        return new FlowerDetectionResponse(detections.flowerId(), detections.vehicleIds(), detections.totalDetections());
    }
}
