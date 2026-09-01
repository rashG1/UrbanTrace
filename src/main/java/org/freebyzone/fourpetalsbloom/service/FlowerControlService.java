package org.freebyzone.fourpetalsbloom.service;


import org.apache.pekko.actor.typed.*;
import org.apache.pekko.actor.typed.javadsl.AskPattern;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerActor;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerCommand;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerDetections;
import org.freebyzone.fourpetalsbloom.common.ActorNames;
import org.freebyzone.fourpetalsbloom.device.DeviceMessage;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FlowerControlService {
    private static final Duration ASK_TIMEOUT = Duration.ofSeconds(3);
    private final ActorSystem<SpawnProtocol.Command> actorSystem ;
    private final Map<String, ActorRef<FlowerCommand>> flowerActors = new ConcurrentHashMap<>();

    public FlowerControlService(ActorSystem<SpawnProtocol.Command> actorSystem) {
        this.actorSystem = actorSystem;
    }

    /** One actor per flower node, created on first use and reused afterwards. */
    public ActorRef<FlowerCommand> flowerActor(String flowerId) {
        return flowerActors.computeIfAbsent(flowerId,
                id -> spawn(FlowerActor.create(id), ActorNames.flower(id)));
    }

    private <T> ActorRef<T> spawn(Behavior<T> behavior, String name) {
        CompletionStage<ActorRef<T>> stage = AskPattern.ask(
                actorSystem,
                (ActorRef<ActorRef<T>> replyTo) -> new SpawnProtocol.Spawn<>(behavior, name, Props.empty(), replyTo),
                ASK_TIMEOUT,
                actorSystem.scheduler());
        return stage.toCompletableFuture().join();
    }

    public FlowerCommand.Ack checkInfo(String flowerId) {
        return AskPattern.<FlowerCommand, FlowerCommand.Ack>ask(
                        flowerActor(flowerId),
                        replyTo -> new FlowerCommand.GetStatus(flowerId, replyTo),
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    /** Hands the raw device reading to the flower node so it can log what it saw. */
    public FlowerCommand.Ack reportVehicleDetected(DeviceMessage message) {
        return AskPattern.<FlowerCommand, FlowerCommand.Ack>ask(
                        flowerActor(message.flowerId()),
                        replyTo -> new FlowerCommand.VehicleDetected(message.vehicleId(), message.type(), replyTo),
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    public FlowerDetections detections(String flowerId) {
        return AskPattern.<FlowerCommand, FlowerDetections>ask(
                        flowerActor(flowerId),
                        FlowerCommand.GetDetections::new,
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }
}
