package org.freebyzone.fourpetalsbloom.map;

public record RoadConnection(String id, String fromFlowerId, String toFlowerId, double lengthMeters, boolean bidirectional) {
}
