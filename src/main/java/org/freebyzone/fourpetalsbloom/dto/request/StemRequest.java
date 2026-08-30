package org.freebyzone.fourpetalsbloom.dto.request;

import java.util.List;

public record StemRequest(
    String stemId,
    List<String> flowerIds
) {

}
