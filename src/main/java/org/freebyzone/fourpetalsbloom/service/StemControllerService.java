package org.freebyzone.fourpetalsbloom.service;

import org.apache.pekko.actor.typed.*;
import org.apache.pekko.actor.typed.javadsl.AskPattern;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerActor;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerCommand;
import org.freebyzone.fourpetalsbloom.actor.stem.StemActor;
import org.freebyzone.fourpetalsbloom.actor.stem.StemCommand;
import org.freebyzone.fourpetalsbloom.actor.stem.StemPresence;
import org.freebyzone.fourpetalsbloom.actor.stem.StemStatus;
import org.freebyzone.fourpetalsbloom.dto.request.StemRequest;
import org.freebyzone.fourpetalsbloom.dto.response.FlowerPresenceResponse;
import org.freebyzone.fourpetalsbloom.dto.response.StemPresenceResponse;
import org.freebyzone.fourpetalsbloom.dto.response.StemResponse;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StemControllerService {
    private static final Duration ASK_TIMEOUT = Duration.ofSeconds(3);
    private final ActorSystem<SpawnProtocol.Command> actorSystem ;
    private final Map<String, ActorRef<StemCommand>> stemActors = new ConcurrentHashMap<>();
    public StemControllerService(ActorSystem<SpawnProtocol.Command> actorSystem) {
        this.actorSystem = actorSystem;
    }

   public ActorRef<StemCommand> stemActor(String stemId, List<String> flowerIds) {
        if(stemActors.containsKey(stemId)) {
            return stemActors.get(stemId);
        }
        stemActors.put(stemId, spawn(StemActor.create(stemId, flowerIds), "stem-" + stemId));
        return stemActors.get(stemId);
    }

    private <T> ActorRef<T> spawn(Behavior<T> behavior, String name) {
        CompletionStage<ActorRef<T>> stage = AskPattern.ask(
                actorSystem,
                (ActorRef<ActorRef<T>> replyTo) -> new SpawnProtocol.Spawn<>(behavior, name, Props.empty(), replyTo),
                ASK_TIMEOUT,
                actorSystem.scheduler());
        return stage.toCompletableFuture().join();
    }

    public StemResponse createStem(StemRequest stemRequest) {
        String stemId = stemRequest.stemId();
        List<String> flowerIds = stemRequest.flowerIds();
        if(stemActors.containsKey(stemId)) {
            throw new IllegalArgumentException("Stem with ID " + stemId + " already exists.");
        }
        ActorRef<StemCommand> stemActor = stemActor(stemId, flowerIds);
        StemStatus status= AskPattern.<StemCommand, StemStatus>ask(
                        stemActor,
                        replyTo -> new StemCommand.CreateFlowers(flowerIds, replyTo),
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
        return new StemResponse(stemId, status.toString());
    }

    public StemStatus getStemStatus(String stemId) {
        ActorRef<StemCommand> stemActor = requireStem(stemId);
        return AskPattern.<StemCommand, StemStatus>ask(
                        stemActor,
                        StemCommand.GetStatus::new,
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
    }

    public StemPresenceResponse getFlowerPresence(String stemId) {
        ActorRef<StemCommand> stemActor = requireStem(stemId);
        StemPresence presence = AskPattern.<StemCommand, StemPresence>ask(
                        stemActor,
                        StemCommand.GetPresenceOfAllFlowers::new,
                        ASK_TIMEOUT,
                        actorSystem.scheduler())
                .toCompletableFuture()
                .join();
        List<FlowerPresenceResponse> present = presence.presentFlowers().stream()
                .map(flower -> new FlowerPresenceResponse(flower.flowerId(), flower.petalIds()))
                .toList();
        return new StemPresenceResponse(presence.stemId(), present, presence.missingFlowerIds(), presence.message());
    }

    private ActorRef<StemCommand> requireStem(String stemId) {
        ActorRef<StemCommand> stemActor = stemActors.get(stemId);
        if (stemActor == null) {
            throw new IllegalArgumentException("Stem with ID " + stemId + " does not exist.");
        }
        return stemActor;
    }


}
