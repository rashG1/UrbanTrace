package org.freebyzone.fourpetalsbloom.dto.response;

import java.util.List;

public record CityStateResponse(List<FlowerResponse> flowers, List<VehicleResponse> vehicles) {
}
