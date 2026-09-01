package org.freebyzone.fourpetalsbloom.actor.flower;

import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.AbstractBehavior;
import org.apache.pekko.actor.typed.javadsl.ActorContext;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Receive;
import org.freebyzone.fourpetalsbloom.actor.stem.StemCommand;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class FlowerActor extends AbstractBehavior <FlowerCommand> {
  private  static final List<String> DEFAULT_PETAL_IDS = List.of("petal1", "petal2", "petal3","petal4");
    private final String flowerId;
    private final List<String> petalIds;
    private final Set<String> seenVehicleIds = new LinkedHashSet<>();
    private int totalDetections = 0;

  public FlowerActor(ActorContext<FlowerCommand> context, String flowerId, List<String> petalIds) {
    super(context);
    this.flowerId = flowerId;
    this.petalIds = petalIds;
  }
  public  static Behavior<FlowerCommand> create(String flowerId) {
    return create(flowerId, DEFAULT_PETAL_IDS);
  }
  public static Behavior<FlowerCommand> create(String flowerId, List<String> petalIds) {
    return Behaviors.setup(context -> new FlowerActor(context, flowerId, petalIds));
  }

  @Override
  public Receive<FlowerCommand> createReceive() {

    return newReceiveBuilder()
        .onMessage(FlowerCommand.GetStatus.class, this::onGetStatus)
        .onMessage(FlowerCommand.GetPresence.class, this::onGetPresence)
        .onMessage(FlowerCommand.VehicleDetected.class, this::onVehicleDetected)
        .onMessage(FlowerCommand.GetDetections.class, this::onGetDetections)
        .build();
  }
  public Behavior<FlowerCommand> onGetStatus(FlowerCommand.GetStatus command) {
      if(flowerId.equals(command.FlowerId())) {
          command.replyTo().tell(new FlowerCommand.Ack(true, "Flower " + flowerId + " is active."));
      } else {
          command.replyTo().tell(new FlowerCommand.Ack(false, "Flower not found."));
      }
      return this;
  }

  public Behavior<FlowerCommand> onGetPresence(FlowerCommand.GetPresence command) {
      // tell the stem actor that this flower is present, and which petals it has
      command.replyTo().tell(new StemCommand.GetFlowerPresence(command.requestId(), new FlowerState(petalIds, flowerId)));
      return this;
  }

  private Behavior<FlowerCommand> onVehicleDetected(FlowerCommand.VehicleDetected command) {
      totalDetections++;
      boolean firstTime = seenVehicleIds.add(command.vehicleId());
      getContext().getLog().info("Flower {} detected {} vehicle {}", flowerId, command.type(), command.vehicleId());
      command.replyTo().tell(new FlowerCommand.Ack(true,
              "Flower " + flowerId + (firstTime ? " first saw " : " saw again ") + command.vehicleId()));
      return this;
  }

  private Behavior<FlowerCommand> onGetDetections(FlowerCommand.GetDetections command) {
      command.replyTo().tell(new FlowerDetections(flowerId, List.copyOf(seenVehicleIds), totalDetections));
      return this;
  }

}
