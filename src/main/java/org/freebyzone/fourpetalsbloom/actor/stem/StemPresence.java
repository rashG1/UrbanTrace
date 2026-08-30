package org.freebyzone.fourpetalsbloom.actor.stem;

import org.freebyzone.fourpetalsbloom.actor.flower.FlowerState;

import java.util.List;

public record StemPresence(String stemId,
                           List<FlowerState> presentFlowers,
                           List<String> missingFlowerIds,
                           String message) {
}
