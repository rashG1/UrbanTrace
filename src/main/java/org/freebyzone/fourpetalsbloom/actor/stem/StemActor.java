package org.freebyzone.fourpetalsbloom.actor.stem;

import org.apache.pekko.actor.typed.ActorRef;
import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.AbstractBehavior;
import org.apache.pekko.actor.typed.javadsl.ActorContext;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Receive;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerActor;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerCommand;
import org.freebyzone.fourpetalsbloom.actor.flower.FlowerState;
import org.freebyzone.fourpetalsbloom.common.ActorNames;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final  class  StemActor extends AbstractBehavior<StemCommand> {
    private static final Duration PRESENCE_TIMEOUT = Duration.ofSeconds(2);

    private final String stemId;
    private final List<String> flowerIds;
    private final Map<String, ActorRef<FlowerCommand>> flowers = new LinkedHashMap<>();
    private final Map<String, PendingPresence> pendingPresence = new HashMap<>();
    private long nextRequestId = 0;

    public StemActor(ActorContext<StemCommand> context, String stemId, List<String> flowerIds) {
        super(context);
        this.stemId = stemId;
        this.flowerIds = flowerIds;
    }

    public static Behavior<StemCommand> create(String stemId, List<String> flowerIds) {
        return Behaviors.setup(context -> new StemActor(context, stemId, flowerIds));
    }

    @Override
    public Receive<StemCommand> createReceive() {
        return newReceiveBuilder()
                .onMessage(StemCommand.CreateFlowers.class, this::onCreateFlowers)
                .onMessage(StemCommand.GetStatus.class, this::onGetStatus)
                .onMessage(StemCommand.GetPresenceOfAllFlowers.class, this::onGetPresenceOfAllFlowers)
                .onMessage(StemCommand.GetFlowerPresence.class, this::onGetFlowerPresence)
                .onMessage(StemCommand.PresenceTimeout.class, this::onPresenceTimeout)
                .build();
    }

    public Behavior<StemCommand> onCreateFlowers(StemCommand.CreateFlowers command) {
        for(String flowerId : flowerIds) {
            getContext().getLog().info("Creating flower with ID: {}", flowerId);
            flowerActor(flowerId);
        }
        command.replyTo().tell(new StemStatus(flowerIds, "Stem " + stemId + " has created " + flowerIds.size() + " flowers."));
        return this;
    }

    public Behavior<StemCommand> onGetStatus(StemCommand.GetStatus command) {
        int activeFlowers = flowerIds.size();
        command.replyTo().tell(new StemStatus(flowerIds, "Stem " + stemId + " has " + activeFlowers + " active flowers."));
        return this;
    }

    public  Behavior<StemCommand> onGetPresenceOfAllFlowers(StemCommand.GetPresenceOfAllFlowers command) {
        String requestId = stemId + "-" + (nextRequestId++);
        PendingPresence pending = new PendingPresence(command.replyTo(), new LinkedHashSet<>(flowerIds), new ArrayList<>());
        if (pending.awaiting().isEmpty()) {
            command.replyTo().tell(reply(pending));
            return this;
        }
        pendingPresence.put(requestId, pending);
        for(String flowerId : flowerIds) {
            flowerActor(flowerId).tell(new FlowerCommand.GetPresence(requestId, getContext().getSelf()));
        }
        getContext().scheduleOnce(PRESENCE_TIMEOUT, getContext().getSelf(), new StemCommand.PresenceTimeout(requestId));
        return this;
    }

    private Behavior<StemCommand> onGetFlowerPresence(StemCommand.GetFlowerPresence command) {
        PendingPresence pending = pendingPresence.get(command.requestId());
        if (pending == null) {
            // late answer, the request was already replied to
            return this;
        }
        if (pending.awaiting().remove(command.state().flowerId())) {
            pending.present().add(command.state());
        }
        if (pending.awaiting().isEmpty()) {
            pendingPresence.remove(command.requestId());
            pending.replyTo().tell(reply(pending));
        }
        return this;
    }

    private Behavior<StemCommand> onPresenceTimeout(StemCommand.PresenceTimeout command) {
        PendingPresence pending = pendingPresence.remove(command.requestId());
        if (pending != null) {
            getContext().getLog().warn("Presence check {} timed out, missing flowers: {}", command.requestId(), pending.awaiting());
            pending.replyTo().tell(reply(pending));
        }
        return this;
    }

    private StemPresence reply(PendingPresence pending) {
        return new StemPresence(
                stemId,
                List.copyOf(pending.present()),
                List.copyOf(pending.awaiting()),
                "Stem " + stemId + ": " + pending.present().size() + " of " + flowerIds.size() + " flowers present.");
    }

    private ActorRef<FlowerCommand> flowerActor(String flowerId) {
        return flowers.computeIfAbsent(flowerId,
                id -> getContext().spawn(FlowerActor.create(id), ActorNames.flower(id)));
    }

    private record PendingPresence(ActorRef<StemPresence> replyTo, Set<String> awaiting, List<FlowerState> present) {
    }
}
