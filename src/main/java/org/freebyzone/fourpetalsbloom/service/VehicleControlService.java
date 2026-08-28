package org.freebyzone.fourpetalsbloom.service;

import org.apache.pekko.actor.typed.ActorRef;
import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.Props;
import org.apache.pekko.actor.typed.SpawnProtocol;
import org.apache.pekko.actor.typed.javadsl.AskPattern;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleActor;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleCommand;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleState;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;
import org.freebyzone.fourpetalsbloom.common.ActorNames;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VehicleControlService {

    private static final Duration ASK_TIMEOUT = Duration.ofSeconds(3);

    private final ActorSystem<SpawnProtocol.Command> actorSystem;
    private final Map<String, ActorRef<VehicleCommand>> vehicleActors = new ConcurrentHashMap<>();

    public VehicleControlService(ActorSystem<SpawnProtocol.Command> actorSystem) {
        this.actorSystem = actorSystem;
    }

    public String spawnVehicle(VehicleType type, String originFlowerId, String destinationFlowerId) {
        String vehicleId = UUID.randomUUID().toString();
        CompletionStage<ActorRef<VehicleCommand>> stage = AskPattern.ask(
                actorSystem,
                (ActorRef<ActorRef<VehicleCommand>> replyTo) -> new SpawnProtocol.Spawn<>(
                        VehicleActor.create(vehicleId, type, originFlowerId, destinationFlowerId),
                        ActorNames.vehicle(vehicleId), Props.empty(), replyTo),
                ASK_TIMEOUT,
                actorSystem.scheduler());
        ActorRef<VehicleCommand> ref = stage.toCompletableFuture().join();
        vehicleActors.put(vehicleId, ref);
        return vehicleId;
    }

    public ActorRef<VehicleCommand> vehicleActor(String vehicleId) {
        ActorRef<VehicleCommand> ref = vehicleActors.get(vehicleId);
        if (ref == null) {
            throw new IllegalArgumentException("Unknown vehicle: " + vehicleId);
        }
        return ref;
    }

    public VehicleState vehicleState(String vehicleId) {
        return AskPattern.<VehicleCommand, VehicleState>ask(
                        vehicleActor(vehicleId), VehicleCommand.GetStatus::new, ASK_TIMEOUT, actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    public List<VehicleState> allVehicleStates() {
        return vehicleActors.keySet().stream()
                .map(this::vehicleState)
                .toList();
    }

    public void blockVehicle(String vehicleId, String reason) {
        AskPattern.<VehicleCommand, VehicleCommand.Ack>ask(
                        vehicleActor(vehicleId),
                        replyTo -> new VehicleCommand.Block(reason, replyTo),
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    public void unblockVehicle(String vehicleId) {
        AskPattern.<VehicleCommand, VehicleCommand.Ack>ask(
                        vehicleActor(vehicleId),
                        VehicleCommand.Unblock::new,
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }
}
