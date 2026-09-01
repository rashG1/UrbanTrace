package org.freebyzone.fourpetalsbloom.dto.response;

import java.util.List;

public record FlowerDetectionResponse(String flowerId, List<String> vehicleIds, int totalDetections) {
}
