package org.freebyzone.fourpetalsbloom.actor.flower;
import org.apache.pekko.actor.typed.ActorRef;
import org.freebyzone.fourpetalsbloom.actor.stem.StemCommand;

public  sealed interface FlowerCommand {
    record GetStatus(String FlowerId,ActorRef<Ack> replyTo) implements FlowerCommand {
    }
    record Ack(boolean success, String message) {
    }

    record GetPresence(String requestId, ActorRef<StemCommand> replyTo) implements FlowerCommand {

    }
}
