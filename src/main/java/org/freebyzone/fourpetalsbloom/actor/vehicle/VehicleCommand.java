package org.freebyzone.fourpetalsbloom.actor.vehicle;

import org.apache.pekko.actor.typed.ActorRef;

public sealed interface VehicleCommand {

    record ArriveAtFlower(String flowerId, ActorRef<Ack> replyTo) implements VehicleCommand {
    }

    record Block(String reason, ActorRef<Ack> replyTo) implements VehicleCommand {
    }

    record Unblock(ActorRef<Ack> replyTo) implements VehicleCommand {
    }

    record GetStatus(ActorRef<VehicleState> replyTo) implements VehicleCommand {
    }

    record Ack(boolean success, String message) {
    }
}
