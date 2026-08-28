package org.freebyzone.fourpetalsbloom.service;


import jakarta.annotation.PostConstruct;
import org.apache.pekko.actor.typed.*;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerActor;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerCommand;
import org.springframework.stereotype.Service;
import org.apache.pekko.actor.typed.javadsl.AskPattern;
import java.time.Duration;
import java.util.concurrent.CompletionStage;

@Service
public class FlowerControlService {
    private static final Duration ASK_TIMEOUT = Duration.ofSeconds(3);
    private final ActorSystem<SpawnProtocol.Command> actorSystem ;

    public FlowerControlService(ActorSystem<SpawnProtocol.Command> actorSystem) {
        this.actorSystem = actorSystem;
    }

    public ActorRef<FlowerCommand> flowerActor(String flowerId) {
        return spawn(FlowerActor.create(flowerId), "flower-" + flowerId);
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
}