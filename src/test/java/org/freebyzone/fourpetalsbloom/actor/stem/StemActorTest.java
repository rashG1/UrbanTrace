package org.freebyzone.fourpetalsbloom.actor.stem;

import org.apache.pekko.actor.testkit.typed.javadsl.ActorTestKit;
import org.apache.pekko.actor.testkit.typed.javadsl.TestProbe;
import org.apache.pekko.actor.typed.ActorRef;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerState;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void createsItsFlowersAndSeesThemAllPresent() {
        ActorRef<StemCommand> stem = testKit.spawn(StemActor.create("S1", List.of("F1", "F2")));
        TestProbe<StemStatus> statusProbe = testKit.createTestProbe();
        TestProbe<StemPresence> presenceProbe = testKit.createTestProbe();

        stem.tell(new StemCommand.CreateFlowers(List.of("F1", "F2"), statusProbe.getRef()));
        assertEquals(List.of("F1", "F2"), statusProbe.receiveMessage().flowerIds());

        stem.tell(new StemCommand.GetPresenceOfAllFlowers(presenceProbe.getRef()));
        StemPresence presence = presenceProbe.receiveMessage();

        assertTrue(presence.missingFlowerIds().isEmpty());
        // the flowers answer concurrently, so only the set matters, not the order
        assertEquals(Set.of("F1", "F2"),
                presence.presentFlowers().stream().map(FlowerState::flowerId).collect(Collectors.toSet()));
    }
}
