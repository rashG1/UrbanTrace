package org.freebyzone.urbantrace.map;

import java.util.List;

public record FlowerDefinition(String id, String name, double x, double y, List<String> petalIds) {
}
