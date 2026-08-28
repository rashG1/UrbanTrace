package org.freebyzone.fourpetalsbloom.actor.flower;

import org.apache.pekko.actor.testkit.typed.javadsl.ActorTestKit;
import org.apache.pekko.actor.testkit.typed.javadsl.TestProbe;
import org.apache.pekko.actor.typed.ActorRef;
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
    void blocksAndUnblocksAPetal() {
        ActorRef<FlowerCommand> flower = testKit.spawn(FlowerActor.create("F1"));
        TestProbe<FlowerCommand.Ack> ackProbe = testKit.createTestProbe();
        TestProbe<FlowerState> stateProbe = testKit.createTestProbe();

        flower.tell(new FlowerCommand.BlockPetal("NORTH", ackProbe.getRef()));
        FlowerCommand.Ack ack = ackProbe.receiveMessage();
        assertTrue(ack.success());

        flower.tell(new FlowerCommand.GetStatus(stateProbe.getRef()));
        FlowerState state = stateProbe.receiveMessage();
        assertEquals(PetalStatus.BLOCKED, state.petals().get("NORTH"));

        flower.tell(new FlowerCommand.UnblockPetal("NORTH", ackProbe.getRef()));
        ackProbe.receiveMessage();

        flower.tell(new FlowerCommand.GetStatus(stateProbe.getRef()));
        state = stateProbe.receiveMessage();
        assertEquals(PetalStatus.OPEN, state.petals().get("NORTH"));
        assertEquals(FlowerStatus.BLOOMING, state.status());
    }

    @Test
    void allPetalsBlockedMeansFlowerIsBlocked() {
        ActorRef<FlowerCommand> flower = testKit.spawn(FlowerActor.create("F2", List.of("NORTH", "SOUTH")));
        TestProbe<FlowerCommand.Ack> ackProbe = testKit.createTestProbe();
        TestProbe<FlowerState> stateProbe = testKit.createTestProbe();

        flower.tell(new FlowerCommand.BlockPetal("NORTH", ackProbe.getRef()));
        ackProbe.receiveMessage();
        flower.tell(new FlowerCommand.BlockPetal("SOUTH", ackProbe.getRef()));
        ackProbe.receiveMessage();

        flower.tell(new FlowerCommand.GetStatus(stateProbe.getRef()));
        FlowerState state = stateProbe.receiveMessage();
        assertEquals(FlowerStatus.BLOCKED, state.status());
    }
}
