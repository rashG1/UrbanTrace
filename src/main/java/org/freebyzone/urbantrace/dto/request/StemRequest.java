package org.freebyzone.urbantrace.dto.request;

import java.util.List;

public record StemRequest(
    String stemId,
    List<String> flowerIds
) {

}
