package org.freebyzone.fourpetalsbloom.dto.response;

import java.util.Map;

public record FlowerResponse(String id, String status, Map<String, String> petals) {
}
