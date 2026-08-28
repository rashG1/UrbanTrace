package org.freebyzone.fourpetalsbloom.simulation;

import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;
import org.freebyzone.fourpetalsbloom.map.CityMap;
import org.freebyzone.fourpetalsbloom.map.CityMapLoader;
import org.freebyzone.fourpetalsbloom.map.FlowerDefinition;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class FakeVehicleGenerator {

    private static final List<VehicleType> TYPES = List.of(VehicleType.values());

    private final CityMapLoader cityMapLoader;
    private final Random random = new Random();

    public FakeVehicleGenerator(CityMapLoader cityMapLoader) {
        this.cityMapLoader = cityMapLoader;
    }

    public GeneratedVehicle generate() {
        CityMap cityMap = cityMapLoader.load();
        List<FlowerDefinition> flowers = cityMap.flowers();
        if (flowers.size() < 2) {
            throw new IllegalStateException("City map needs at least two flowers to generate a vehicle");
        }
        FlowerDefinition origin = flowers.get(random.nextInt(flowers.size()));
        FlowerDefinition destination = randomOtherFlower(flowers, origin);
        VehicleType type = TYPES.get(random.nextInt(TYPES.size()));
        return new GeneratedVehicle(type, origin.id(), destination.id());
    }

    private FlowerDefinition randomOtherFlower(List<FlowerDefinition> flowers, FlowerDefinition exclude) {
        FlowerDefinition candidate;
        do {
            candidate = flowers.get(random.nextInt(flowers.size()));
        } while (candidate.id().equals(exclude.id()));
        return candidate;
    }

    public record GeneratedVehicle(VehicleType type, String originFlowerId, String destinationFlowerId) {
    }
}
