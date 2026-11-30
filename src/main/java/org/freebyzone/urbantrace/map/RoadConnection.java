package org.freebyzone.urbantrace.map;

public record RoadConnection(String id, String fromFlowerId, String toFlowerId, double lengthMeters, boolean bidirectional) {
}
