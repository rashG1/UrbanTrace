package org.freebyzone.fourpetalsbloom.actor.vehicle;

import org.apache.pekko.actor.typed.ActorRef;

import java.time.Instant;

public sealed interface VehicleCommand {

    /** A node device at a flower reported this vehicle, so move it to that flower and petal. */
    record SeenAtNode(String flowerId, String petalId, Instant detectedAt, ActorRef<VehicleState> replyTo)
            implements VehicleCommand {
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
