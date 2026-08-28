package org.freebyzone.fourpetalsbloom.actor.stem;

import org.apache.pekko.actor.testkit.typed.javadsl.ActorTestKit;
import org.apache.pekko.actor.testkit.typed.javadsl.TestProbe;
import org.apache.pekko.actor.typed.ActorRef;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StemActorTest {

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
    void blocksAndUnblocksStem() {
        ActorRef<StemCommand> stem = testKit.spawn(StemActor.create("S1", "F1", "F2", 500.0));
        TestProbe<StemCommand.Ack> ackProbe = testKit.createTestProbe();
        TestProbe<StemState> stateProbe = testKit.createTestProbe();

        stem.tell(new StemCommand.Block(ackProbe.getRef()));
        ackProbe.receiveMessage();

        stem.tell(new StemCommand.GetStatus(stateProbe.getRef()));
        assertTrue(stateProbe.receiveMessage().blocked());

        stem.tell(new StemCommand.Unblock(ackProbe.getRef()));
        ackProbe.receiveMessage();

        stem.tell(new StemCommand.GetStatus(stateProbe.getRef()));
        assertFalse(stateProbe.receiveMessage().blocked());
    }
}
