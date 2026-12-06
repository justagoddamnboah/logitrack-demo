package DomainModel;

import java.util.Objects;

public class DeliveryRoute {
    private final String origin;
    private final String destination;

    public DeliveryRoute(String origin, String destination) {
        this.origin = requirePlace(origin);
        this.destination = requirePlace(destination);
    }

    private static String requirePlace(String place) {
        if (place == null || place.trim().isEmpty()) {
            throw new IllegalArgumentException("Не задан пункт отправления или назначения");
        }
        return place.trim();
    }

    public String getOrigin() {
        return origin;
    }
    public String getDestination() {
        return destination;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DeliveryRoute)) {
            return false;
        }
        DeliveryRoute route = (DeliveryRoute) other;
        return origin.equals(route.origin) && destination.equals(route.destination);
    }

    @Override
    public int hashCode() {
        return Objects.hash(origin, destination);
    }

    @Override
    public String toString() {
        return origin + " - " + destination;
    }
}