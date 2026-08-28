package org.freebyzone.fourpetalsbloom.actor.vehicle;

import org.apache.pekko.actor.testkit.typed.javadsl.ActorTestKit;
import org.apache.pekko.actor.testkit.typed.javadsl.TestProbe;
import org.apache.pekko.actor.typed.ActorRef;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleActorTest {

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
    void movesTowardsDestinationAndArrives() {
        ActorRef<VehicleCommand> vehicle = testKit.spawn(VehicleActor.create("V1", VehicleType.CAR, "F1", "F2"));
        TestProbe<VehicleCommand.Ack> ackProbe = testKit.createTestProbe();
        TestProbe<VehicleState> stateProbe = testKit.createTestProbe();

        vehicle.tell(new VehicleCommand.ArriveAtFlower("F2", ackProbe.getRef()));
        ackProbe.receiveMessage();

        vehicle.tell(new VehicleCommand.GetStatus(stateProbe.getRef()));
        VehicleState state = stateProbe.receiveMessage();
        assertEquals(VehicleStatus.ARRIVED, state.status());
        assertEquals("F2", state.currentFlowerId());
    }

    @Test
    void blockedVehicleRejectsMovement() {
        ActorRef<VehicleCommand> vehicle = testKit.spawn(VehicleActor.create("V2", VehicleType.CAR, "F1", "F2"));
        TestProbe<VehicleCommand.Ack> ackProbe = testKit.createTestProbe();

        vehicle.tell(new VehicleCommand.Block("obstacle", ackProbe.getRef()));
        ackProbe.receiveMessage();

        vehicle.tell(new VehicleCommand.ArriveAtFlower("F2", ackProbe.getRef()));
        VehicleCommand.Ack ack = ackProbe.receiveMessage();
        assertFalse(ack.success());
    }
}
