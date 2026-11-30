package org.freebyzone.urbantrace.actor.stem;

import org.freebyzone.urbantrace.actor.flower.FlowerState;

import java.util.List;

public record StemPresence(String stemId,
                           List<FlowerState> presentFlowers,
                           List<String> missingFlowerIds,
                           String message) {
}
