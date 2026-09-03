package org.freebyzone.fourpetalsbloom.actor.vehicle;

import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.AbstractBehavior;
import org.apache.pekko.actor.typed.javadsl.ActorContext;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Receive;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * One actor per real vehicle. It is created the first time a node device sees the vehicle and
 * from then on it only keeps track of which flower node the vehicle is passing.
 */
public final class VehicleActor extends AbstractBehavior<VehicleCommand> {

    private final String vehicleId;
    private final VehicleType type;
    private final String entryFlowerId;
    private final List<String> visitedFlowerIds = new ArrayList<>();

    private String currentFlowerId;
    private String currentPetalId;
    private VehicleStatus status;
    private Instant lastSeenAt;

    private VehicleActor(ActorContext<VehicleCommand> context, String vehicleId, VehicleType type,
                         String entryFlowerId, String entryPetalId) {
        super(context);
        this.vehicleId = vehicleId;
        this.type = type;
        this.entryFlowerId = entryFlowerId;
        this.currentFlowerId = entryFlowerId;
        this.currentPetalId = entryPetalId;
        this.visitedFlowerIds.add(entryFlowerId);
        this.status = VehicleStatus.MOVING;
        this.lastSeenAt = Instant.now();
    }

    public static Behavior<VehicleCommand> create(String vehicleId, VehicleType type,
                                                  String entryFlowerId, String entryPetalId) {
        return Behaviors.setup(context -> new VehicleActor(context, vehicleId, type, entryFlowerId, entryPetalId));
    }

    @Override
    public Receive<VehicleCommand> createReceive() {
        return newReceiveBuilder()
                .onMessage(VehicleCommand.SeenAtNode.class, this::onSeenAtNode)
                .onMessage(VehicleCommand.Block.class, this::onBlock)
                .onMessage(VehicleCommand.Unblock.class, this::onUnblock)
                .onMessage(VehicleCommand.GetStatus.class, this::onGetStatus)
                .build();
    }

    private Behavior<VehicleCommand> onSeenAtNode(VehicleCommand.SeenAtNode command) {
        this.lastSeenAt = command.detectedAt();
        this.currentPetalId = command.petalId();
        if (!currentFlowerId.equals(command.flowerId())) {
            this.currentFlowerId = command.flowerId();
            this.visitedFlowerIds.add(command.flowerId());
        }
        // a blocked vehicle stays blocked, we only refresh where it is
        if (status != VehicleStatus.BLOCKED) {
            this.status = VehicleStatus.MOVING;
        }
        getContext().getLog().info("Vehicle {} seen at flower {} petal {}", vehicleId, currentFlowerId, currentPetalId);
        command.replyTo().tell(state());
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
        command.replyTo().tell(state());
        return this;
    }

    private VehicleState state() {
        return new VehicleState(vehicleId, type, status, entryFlowerId, currentFlowerId, currentPetalId,
                List.copyOf(visitedFlowerIds), lastSeenAt);
    }
}
