package org.freebyzone.fourpetalsbloom.actor.flower;

import org.apache.pekko.actor.testkit.typed.javadsl.ActorTestKit;
import org.apache.pekko.actor.testkit.typed.javadsl.TestProbe;
import org.apache.pekko.actor.typed.ActorRef;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlowerActorTest {

    private static ActorTestKit testKit;

    @BeforeAll
    static void setup() {
        testKit = ActorTestKit.create();
    }

    @AfterAll
    static void teardown() {
        testKit.shutdownTestKit();
    }

    @Test
    void reportsItsOwnStatus() {
        ActorRef<FlowerCommand> flower = testKit.spawn(FlowerActor.create("F1"));
        TestProbe<FlowerCommand.Ack> ackProbe = testKit.createTestProbe();

        flower.tell(new FlowerCommand.GetStatus("F1", ackProbe.getRef()));

        assertTrue(ackProbe.receiveMessage().success());
    }

    @Test
    void countsTheVehiclesItsDeviceDetects() {
        ActorRef<FlowerCommand> flower = testKit.spawn(FlowerActor.create("F2", List.of("NORTH", "SOUTH")));
        TestProbe<FlowerCommand.Ack> ackProbe = testKit.createTestProbe();
        TestProbe<FlowerDetections> detectionsProbe = testKit.createTestProbe();

        flower.tell(new FlowerCommand.VehicleDetected("V1", VehicleType.CAR, ackProbe.getRef()));
        ackProbe.receiveMessage();
        flower.tell(new FlowerCommand.VehicleDetected("V1", VehicleType.CAR, ackProbe.getRef()));
        ackProbe.receiveMessage();
        flower.tell(new FlowerCommand.VehicleDetected("V2", VehicleType.INTRUDER, ackProbe.getRef()));
        ackProbe.receiveMessage();

        flower.tell(new FlowerCommand.GetDetections(detectionsProbe.getRef()));
        FlowerDetections detections = detectionsProbe.receiveMessage();

        assertEquals(List.of("V1", "V2"), detections.vehicleIds());
        assertEquals(3, detections.totalDetections());
    }
}
