package org.freebyzone.fourpetalsbloom.actor.flower;
import org.apache.pekko.actor.typed.ActorRef;

public  sealed interface FlowerCommand {
    record GetStatus(String FlowerId,ActorRef<Ack> replyTo) implements FlowerCommand {
    }
    record Ack(boolean success, String message) {
    }
}