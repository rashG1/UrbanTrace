package org.freebyzone.fourpetalsbloom.simulation;

import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.SpawnProtocol;
import org.freebyzone.fourpetalsbloom.map.CityMap;
import org.freebyzone.fourpetalsbloom.map.CityMapLoader;
import org.freebyzone.fourpetalsbloom.map.FlowerDefinition;
import org.freebyzone.fourpetalsbloom.map.RoadConnection;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulationServiceTest {

    private static ActorSystem<SpawnProtocol.Command> actorSystem;

    @BeforeAll
    static void setup() {
        actorSystem = ActorSystem.create(SpawnProtocol.create(), "simulation-test-system");
    }

    @AfterAll
    static void teardown() {
        actorSystem.terminate();
    }

    @Test
    void generatorProducesDistinctOriginAndDestination() {
        FakeVehicleGenerator generator = new FakeVehicleGenerator(new StubCityMapLoader());

        FakeVehicleGenerator.GeneratedVehicle generated = generator.generate();

        assertNotEquals(generated.originFlowerId(), generated.destinationFlowerId());
    }

    @Test
    void simulationStartsAndStopsSpawning() throws InterruptedException {
        FakeVehicleGenerator generator = new FakeVehicleGenerator(new StubCityMapLoader());
        VehicleControlService vehicleControlService = new VehicleControlService(actorSystem);
        SimulationConfig config = new SimulationConfig();
        config.setVehicleSpawnIntervalMs(50);
        config.setMaxVehicles(2);

        SimulationService simulationService = new SimulationService(generator, vehicleControlService, config);

        assertFalse(simulationService.isRunning());
        simulationService.start();
        assertTrue(simulationService.isRunning());
        Thread.sleep(300);
        simulationService.stop();
        assertFalse(simulationService.isRunning());
    }

    private static final class StubCityMapLoader extends CityMapLoader {
        StubCityMapLoader() {
            super(new JsonMapper());
        }

        @Override
        public CityMap load() {
            return new CityMap(
                    List.of(
                            new FlowerDefinition("F1", "Rose Junction", 0, 0, List.of("NORTH", "SOUTH")),
                            new FlowerDefinition("F2", "Lily Square", 10, 0, List.of("NORTH", "SOUTH"))
                    ),
                    List.of(new RoadConnection("S1", "F1", "F2", 500.0, true))
            );
        }
    }
}
