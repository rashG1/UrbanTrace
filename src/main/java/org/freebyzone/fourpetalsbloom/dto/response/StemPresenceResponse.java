package org.freebyzone.fourpetalsbloom.dto.response;

import java.util.List;

public record StemPresenceResponse(
        String stemId,
        List<FlowerPresenceResponse> presentFlowers,
        List<String> missingFlowerIds,
        String message) {
}
