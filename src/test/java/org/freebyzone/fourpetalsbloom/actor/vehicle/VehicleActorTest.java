package org.freebyzone.fourpetalsbloom.actor.vehicle;

import org.apache.pekko.actor.testkit.typed.javadsl.ActorTestKit;
import org.apache.pekko.actor.testkit.typed.javadsl.TestProbe;
import org.apache.pekko.actor.typed.ActorRef;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    void followsTheNodesItIsSeenAt() {
        ActorRef<VehicleCommand> vehicle = testKit.spawn(VehicleActor.create("V1", VehicleType.CAR, "F1", "NORTH"));
        TestProbe<VehicleState> stateProbe = testKit.createTestProbe();

        vehicle.tell(new VehicleCommand.SeenAtNode("F2", "EAST", Instant.now(), stateProbe.getRef()));
        stateProbe.receiveMessage();
        vehicle.tell(new VehicleCommand.SeenAtNode("F3", "SOUTH", Instant.now(), stateProbe.getRef()));
        VehicleState state = stateProbe.receiveMessage();

        assertEquals("F3", state.currentFlowerId());
        assertEquals("F1", state.entryFlowerId());
        assertEquals("SOUTH", state.currentPetalId());
        assertEquals(List.of("F1", "F2", "F3"), state.visitedFlowerIds());
        assertEquals(VehicleStatus.MOVING, state.status());
    }

    @Test
    void seeingTheSameNodeTwiceDoesNotRepeatThePath() {
        ActorRef<VehicleCommand> vehicle = testKit.spawn(VehicleActor.create("V2", VehicleType.BIKE, "F1", "NORTH"));
        TestProbe<VehicleState> stateProbe = testKit.createTestProbe();

        vehicle.tell(new VehicleCommand.SeenAtNode("F1", "WEST", Instant.now(), stateProbe.getRef()));
        VehicleState state = stateProbe.receiveMessage();

        assertEquals(List.of("F1"), state.visitedFlowerIds());
        // same node, but the device saw it on a different petal
        assertEquals("WEST", state.currentPetalId());
    }

    @Test
    void blockedVehicleKeepsItsStatusWhileStillBeingTracked() {
        ActorRef<VehicleCommand> vehicle = testKit.spawn(VehicleActor.create("V3", VehicleType.INTRUDER, "F1", "NORTH"));
        TestProbe<VehicleCommand.Ack> ackProbe = testKit.createTestProbe();
        TestProbe<VehicleState> stateProbe = testKit.createTestProbe();

        vehicle.tell(new VehicleCommand.Block("intruder", ackProbe.getRef()));
        ackProbe.receiveMessage();

        vehicle.tell(new VehicleCommand.SeenAtNode("F2", "EAST", Instant.now(), stateProbe.getRef()));
        VehicleState state = stateProbe.receiveMessage();

        assertEquals(VehicleStatus.BLOCKED, state.status());
        assertEquals("F2", state.currentFlowerId());
    }
}
