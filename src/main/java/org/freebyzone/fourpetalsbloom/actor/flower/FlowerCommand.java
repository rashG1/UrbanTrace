package org.freebyzone.fourpetalsbloom.actor.flower;

import org.apache.pekko.actor.typed.ActorRef;
import org.freebyzone.fourpetalsbloom.actor.stem.StemCommand;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;

public sealed interface FlowerCommand {

    record GetStatus(String FlowerId, ActorRef<Ack> replyTo) implements FlowerCommand {
    }

    record Ack(boolean success, String message) {
    }

    record GetPresence(String requestId, ActorRef<StemCommand> replyTo) implements FlowerCommand {
    }

    /** The node device on this flower detected a vehicle passing or waiting. */
    record VehicleDetected(String vehicleId, VehicleType type, ActorRef<Ack> replyTo) implements FlowerCommand {
    }

    record GetDetections(ActorRef<FlowerDetections> replyTo) implements FlowerCommand {
    }
}
