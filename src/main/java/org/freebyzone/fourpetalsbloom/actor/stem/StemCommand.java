package org.freebyzone.fourpetalsbloom.actor.stem;

import org.apache.pekko.actor.typed.ActorRef;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerState;

import java.util.List;

public sealed interface StemCommand {
    record CreateFlowers(List<String> flowerIds, ActorRef<StemStatus> replyTo) implements StemCommand {
    }

    record GetStatus( ActorRef<StemStatus> replyTo) implements StemCommand {
    }

    record Ack(boolean success, String message) implements StemCommand {
    }

    record GetPresenceOfAllFlowers( ActorRef<StemPresence> replyTo) implements StemCommand {

    }

    /** Reply a flower sends back to its stem for a GetPresence request. */
    record GetFlowerPresence(String requestId, FlowerState state) implements StemCommand {
    }

    /** Self message: give up waiting for the flowers that never answered. */
    record PresenceTimeout(String requestId) implements StemCommand {
    }
}
