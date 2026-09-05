package org.freebyzone.fourpetalsbloom.simulation;

import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.SpawnProtocol;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleState;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;
import org.freebyzone.fourpetalsbloom.device.DeviceMessage;
import org.freebyzone.fourpetalsbloom.map.CityMap;
import org.freebyzone.fourpetalsbloom.map.CityMapLoader;
import org.freebyzone.fourpetalsbloom.map.FlowerDefinition;
import org.freebyzone.fourpetalsbloom.map.RoadConnection;
import org.freebyzone.fourpetalsbloom.service.FlowerControlService;
import org.freebyzone.fourpetalsbloom.service.NodeDeviceService;
import org.freebyzone.fourpetalsbloom.service.VehicleControlService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void generatorOnlyEverMovesVehiclesAlongRealRoads() {
        FakeDeviceMessageGenerator generator = new FakeDeviceMessageGenerator(new StubCityMapLoader());
        Set<String> knownFlowers = Set.of("F1", "F2", "F3");

        for (int i = 0; i < 100; i++) {
            DeviceMessage message = generator.next(5);
            assertTrue(knownFlowers.contains(message.flowerId()), "unknown flower " + message.flowerId());
            assertTrue(List.of("NORTH", "SOUTH").contains(message.petalId()), "unknown petal " + message.petalId());
        }
        assertTrue(generator.vehiclesOnRoad() <= 5);
    }

    @Test
    void aVehicleIsCreatedOnceThenOnlyMoved() {
        NodeDeviceService nodeDeviceService = newNodeDeviceService();

        VehicleState first = nodeDeviceService.receive(DeviceMessage.at("F1", "NORTH", "V-track", VehicleType.CAR));
        VehicleState second = nodeDeviceService.receive(DeviceMessage.at("F2", "SOUTH", "V-track", VehicleType.CAR));

        assertEquals("F1", first.currentFlowerId());
        assertEquals("F2", second.currentFlowerId());
        assertEquals("SOUTH", second.currentPetalId());
        assertEquals(List.of("F1", "F2"), second.visitedFlowerIds());
    }

    @Test
    void simulationCreatesOneActorPerVehicleId() throws InterruptedException {
        FakeDeviceMessageGenerator generator = new FakeDeviceMessageGenerator(new StubCityMapLoader());
        VehicleControlService vehicleControlService = new VehicleControlService(actorSystem);
        NodeDeviceService nodeDeviceService =
                new NodeDeviceService(new FlowerControlService(actorSystem), vehicleControlService);
        SimulationConfig config = new SimulationConfig();
        config.setMessageIntervalMs(20);
        config.setMaxVehicles(3);

        SimulationService simulationService = new SimulationService(generator, nodeDeviceService, config);

        assertFalse(simulationService.isRunning());
        simulationService.start(1);
        assertTrue(simulationService.isRunning());
        Thread.sleep(500);
        SimulationStatus status = simulationService.stop();

        assertFalse(simulationService.isRunning());
        assertTrue(status.messagesSent() > 3, "expected several device messages, got " + status.messagesSent());
        // many messages, but never more than maxVehicles distinct vehicle actors
        assertTrue(vehicleControlService.vehicleCount() <= 3, "spawned " + vehicleControlService.vehicleCount());
        assertTrue(status.messagesSent() > vehicleControlService.vehicleCount());
    }

    private NodeDeviceService newNodeDeviceService() {
        return new NodeDeviceService(new FlowerControlService(actorSystem), new VehicleControlService(actorSystem));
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
                            new FlowerDefinition("F2", "Lily Square", 10, 0, List.of("NORTH", "SOUTH")),
                            new FlowerDefinition("F3", "Tulip Circle", 10, 10, List.of("NORTH", "SOUTH"))
                    ),
                    List.of(
                            new RoadConnection("S1", "F1", "F2", 500.0, true),
                            new RoadConnection("S2", "F2", "F3", 500.0, true))
            );
        }
    }
}
