package org.freebyzone.urbantrace.dto.response;

import java.util.List;

public record FlowerDetectionResponse(String flowerId, List<String> vehicleIds, int totalDetections) {
}
