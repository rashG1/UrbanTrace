package org.freebyzone.fourpetalsbloom.actor.vehicle;

import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.AbstractBehavior;
import org.apache.pekko.actor.typed.javadsl.ActorContext;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Receive;

public final class VehicleActor extends AbstractBehavior<VehicleCommand> {

    private final String vehicleId;
    private final VehicleType type;
    private final String destinationFlowerId;
    private String currentFlowerId;
    private VehicleStatus status;

    private VehicleActor(ActorContext<VehicleCommand> context, String vehicleId, VehicleType type,
                          String originFlowerId, String destinationFlowerId) {
        super(context);
        this.vehicleId = vehicleId;
        this.type = type;
        this.currentFlowerId = originFlowerId;
        this.destinationFlowerId = destinationFlowerId;
        this.status = VehicleStatus.MOVING;
    }

    public static Behavior<VehicleCommand> create(String vehicleId, VehicleType type,
                                                    String originFlowerId, String destinationFlowerId) {
        return Behaviors.setup(context ->
                new VehicleActor(context, vehicleId, type, originFlowerId, destinationFlowerId));
    }

    @Override
    public Receive<VehicleCommand> createReceive() {
        return newReceiveBuilder()
                .onMessage(VehicleCommand.ArriveAtFlower.class, this::onArriveAtFlower)
                .onMessage(VehicleCommand.Block.class, this::onBlock)
                .onMessage(VehicleCommand.Unblock.class, this::onUnblock)
                .onMessage(VehicleCommand.GetStatus.class, this::onGetStatus)
                .build();
    }

    private Behavior<VehicleCommand> onArriveAtFlower(VehicleCommand.ArriveAtFlower command) {
        if (status == VehicleStatus.BLOCKED) {
            command.replyTo().tell(new VehicleCommand.Ack(false, "Vehicle is blocked"));
            return this;
        }
        this.currentFlowerId = command.flowerId();
        this.status = command.flowerId().equals(destinationFlowerId) ? VehicleStatus.ARRIVED : VehicleStatus.MOVING;
        command.replyTo().tell(new VehicleCommand.Ack(true, "Arrived at " + command.flowerId()));
        return this;
    }

    private Behavior<VehicleCommand> onBlock(VehicleCommand.Block command) {
        this.status = VehicleStatus.BLOCKED;
        command.replyTo().tell(new VehicleCommand.Ack(true, "Vehicle blocked: " + command.reason()));
        return this;
    }

    private Behavior<VehicleCommand> onUnblock(VehicleCommand.Unblock command) {
        this.status = VehicleStatus.WAITING;
        command.replyTo().tell(new VehicleCommand.Ack(true, "Vehicle unblocked"));
        return this;
    }

    private Behavior<VehicleCommand> onGetStatus(VehicleCommand.GetStatus command) {
        command.replyTo().tell(new VehicleState(vehicleId, type, status, currentFlowerId, destinationFlowerId));
        return this;
    }
}
