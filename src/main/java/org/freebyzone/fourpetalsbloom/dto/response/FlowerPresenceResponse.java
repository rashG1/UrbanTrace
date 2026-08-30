package org.freebyzone.fourpetalsbloom.dto.response;

import java.util.List;

public record FlowerPresenceResponse(
        String flowerId,
        List<String> petalIds) {
}
