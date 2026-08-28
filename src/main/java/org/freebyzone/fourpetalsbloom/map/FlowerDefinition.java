package org.freebyzone.fourpetalsbloom.map;

import java.util.List;

public record FlowerDefinition(String id, String name, double x, double y, List<String> petalIds) {
}
