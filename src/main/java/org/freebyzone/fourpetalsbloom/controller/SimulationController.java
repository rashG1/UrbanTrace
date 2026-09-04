package org.freebyzone.fourpetalsbloom.controller;

import org.freebyzone.fourpetalsbloom.dto.response.SimulationStatusResponse;
import org.freebyzone.fourpetalsbloom.simulation.SimulationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/simulation")
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    /** POST /simulation/start?minutes=60 to run the city for an hour, default is the configured 1 minute. */
    @PostMapping("/start")
    public SimulationStatusResponse start(@RequestParam(required = false) Long minutes) {
        return SimulationStatusResponse.from(
                minutes == null ? simulationService.start() : simulationService.start(minutes));
    }

    @PostMapping("/stop")
    public SimulationStatusResponse stop() {
        return SimulationStatusResponse.from(simulationService.stop());
    }

    @GetMapping("/status")
    public SimulationStatusResponse status() {
        return SimulationStatusResponse.from(simulationService.status());
    }
}
