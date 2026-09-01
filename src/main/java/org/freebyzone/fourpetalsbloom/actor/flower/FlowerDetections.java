package org.freebyzone.fourpetalsbloom.actor.flower;

import java.util.List;

/** What the node device on this flower has seen so far. */
public record FlowerDetections(String flowerId, List<String> vehicleIds, int totalDetections) {
}
