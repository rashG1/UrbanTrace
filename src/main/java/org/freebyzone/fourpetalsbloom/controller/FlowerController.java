package org.freebyzone.fourpetalsbloom.controller;

import org.freebyzone.fourpetalsbloom.service.FlowerControlService;
import org.springframework.web.bind.annotation.GetMapping;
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
    public void checkInfo(String flowerId) {
        flowerControlService.CheckInfo(flowerId);
    }
}