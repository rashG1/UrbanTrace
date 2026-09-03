package org.freebyzone.fourpetalsbloom.service;

import org.apache.pekko.actor.typed.ActorRef;
import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.Props;
import org.apache.pekko.actor.typed.SpawnProtocol;
import org.apache.pekko.actor.typed.javadsl.AskPattern;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleActor;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleCommand;
import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleState;
import org.freebyzone.fourpetalsbloom.common.ActorNames;
import org.freebyzone.fourpetalsbloom.device.DeviceMessage;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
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

    /**
     * Creates the vehicle actor the first time we hear about the vehicle, otherwise it just
     * updates the flower node the vehicle is passing right now.
     */
    public VehicleState trackAtFlower(DeviceMessage message) {
        ActorRef<VehicleCommand> vehicle = vehicleActors.computeIfAbsent(message.vehicleId(),
                id -> spawn(VehicleActor.create(id, message.type(), message.flowerId(), message.petalId()),
                        ActorNames.vehicle(id)));
        return AskPattern.<VehicleCommand, VehicleState>ask(
                        vehicle,
                        replyTo -> new VehicleCommand.SeenAtNode(
                                message.flowerId(), message.petalId(), message.detectedAt(), replyTo),
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    public boolean isKnown(String vehicleId) {
        return vehicleActors.containsKey(vehicleId);
    }

    public int vehicleCount() {
        return vehicleActors.size();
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

    public VehicleCommand.Ack blockVehicle(String vehicleId, String reason) {
        return AskPattern.<VehicleCommand, VehicleCommand.Ack>ask(
                        vehicleActor(vehicleId),
                        replyTo -> new VehicleCommand.Block(reason, replyTo),
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    public VehicleCommand.Ack unblockVehicle(String vehicleId) {
        return AskPattern.<VehicleCommand, VehicleCommand.Ack>ask(
                        vehicleActor(vehicleId),
                        VehicleCommand.Unblock::new,
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    private <T> ActorRef<T> spawn(Behavior<T> behavior, String name) {
        CompletionStage<ActorRef<T>> stage = AskPattern.ask(
                actorSystem,
                (ActorRef<ActorRef<T>> replyTo) -> new SpawnProtocol.Spawn<>(behavior, name, Props.empty(), replyTo),
                ASK_TIMEOUT,
                actorSystem.scheduler());
        return stage.toCompletableFuture().join();
    }
}
