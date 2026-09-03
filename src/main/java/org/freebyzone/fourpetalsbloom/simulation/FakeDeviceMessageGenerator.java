package org.freebyzone.fourpetalsbloom.simulation;

import org.freebyzone.fourpetalsbloom.actor.vehicle.VehicleType;
import org.freebyzone.fourpetalsbloom.device.DeviceMessage;
import org.freebyzone.fourpetalsbloom.map.CityMap;
import org.freebyzone.fourpetalsbloom.map.CityMapLoader;
import org.freebyzone.fourpetalsbloom.map.FlowerDefinition;
import org.freebyzone.fourpetalsbloom.map.RoadConnection;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Fakes the device readings a real city would produce. Every call either lets a brand new
 * vehicle enter the city at some flower, or moves a vehicle we already know to a neighbour
 * flower, which is what makes the same vehicle id show up at different nodes over time.
 */
@Component
public class FakeDeviceMessageGenerator {

    /** Repeated entries make the common vehicles show up more often than an intruder. */
    private static final List<VehicleType> TRAFFIC_MIX = List.of(
            VehicleType.CAR, VehicleType.CAR, VehicleType.CAR, VehicleType.CAR, VehicleType.CAR,
            VehicleType.VAN, VehicleType.VAN,
            VehicleType.BIKE, VehicleType.BIKE,
            VehicleType.EMERGENCY,
            VehicleType.INTRUDER);

    private static final int CHANCE_TO_MOVE_EXISTING_PERCENT = 65;

    private final CityMapLoader cityMapLoader;
    private final Random random = new Random();
    private final Map<String, OnRoad> vehiclesOnRoad = new LinkedHashMap<>();
    private int nextVehicleNumber = 1;

    public FakeDeviceMessageGenerator(CityMapLoader cityMapLoader) {
        this.cityMapLoader = cityMapLoader;
    }

    public synchronized DeviceMessage next(int maxVehicles) {
        CityMap cityMap = cityMapLoader.load();
        List<FlowerDefinition> flowers = cityMap.flowers();
        if (flowers.isEmpty()) {
            throw new IllegalStateException("City map has no flower nodes");
        }
        boolean roomForMore = vehiclesOnRoad.size() < maxVehicles;
        if (!vehiclesOnRoad.isEmpty() && (!roomForMore || random.nextInt(100) < CHANCE_TO_MOVE_EXISTING_PERCENT)) {
            return moveKnownVehicle(cityMap);
        }
        return newVehicleEntersCity(cityMap, flowers);
    }

    public synchronized int vehiclesOnRoad() {
        return vehiclesOnRoad.size();
    }

    public synchronized void reset() {
        vehiclesOnRoad.clear();
        nextVehicleNumber = 1;
    }

    private DeviceMessage newVehicleEntersCity(CityMap cityMap, List<FlowerDefinition> flowers) {
        String vehicleId = "V" + nextVehicleNumber++;
        VehicleType type = TRAFFIC_MIX.get(random.nextInt(TRAFFIC_MIX.size()));
        FlowerDefinition flower = flowers.get(random.nextInt(flowers.size()));
        String petalId = randomPetalOf(cityMap, flower.id());
        vehiclesOnRoad.put(vehicleId, new OnRoad(type, flower.id()));
        return DeviceMessage.at(flower.id(), petalId, vehicleId, type);
    }

    private DeviceMessage moveKnownVehicle(CityMap cityMap) {
        List<String> ids = new ArrayList<>(vehiclesOnRoad.keySet());
        String vehicleId = ids.get(random.nextInt(ids.size()));
        OnRoad onRoad = vehiclesOnRoad.get(vehicleId);

        List<String> neighbours = neighboursOf(cityMap, onRoad.flowerId());
        // no road out of this node, the device just sees it again where it is
        String nextFlowerId = neighbours.isEmpty()
                ? onRoad.flowerId()
                : neighbours.get(random.nextInt(neighbours.size()));

        vehiclesOnRoad.put(vehicleId, new OnRoad(onRoad.type(), nextFlowerId));
        return DeviceMessage.at(nextFlowerId, randomPetalOf(cityMap, nextFlowerId), vehicleId, onRoad.type());
    }

    /** Which petal of that flower the device saw the vehicle on. */
    private String randomPetalOf(CityMap cityMap, String flowerId) {
        for (FlowerDefinition flower : cityMap.flowers()) {
            if (flower.id().equals(flowerId) && flower.petalIds() != null && !flower.petalIds().isEmpty()) {
                return flower.petalIds().get(random.nextInt(flower.petalIds().size()));
            }
        }
        return null;
    }

    private List<String> neighboursOf(CityMap cityMap, String flowerId) {
        List<String> neighbours = new ArrayList<>();
        for (RoadConnection connection : cityMap.connections()) {
            if (connection.fromFlowerId().equals(flowerId)) {
                neighbours.add(connection.toFlowerId());
            } else if (connection.bidirectional() && connection.toFlowerId().equals(flowerId)) {
                neighbours.add(connection.fromFlowerId());
            }
        }
        return neighbours;
    }

    private record OnRoad(VehicleType type, String flowerId) {
    }
}
