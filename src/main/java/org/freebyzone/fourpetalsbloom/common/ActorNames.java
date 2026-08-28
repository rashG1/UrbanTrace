package org.freebyzone.fourpetalsbloom.common;

public final class ActorNames {

    private ActorNames() {
    }

    public static String flower(String flowerId) {
        return "flower-" + flowerId;
    }

    public static String stem(String stemId) {
        return "stem-" + stemId;
    }

    public static String vehicle(String vehicleId) {
        return "vehicle-" + vehicleId;
    }
}
