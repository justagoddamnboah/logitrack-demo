package DomainModel;

import java.time.Duration;
import java.time.LocalDateTime;

public final class OrderLifecycleService {
    private final Duration inactivityTimeout;

    public OrderLifecycleService(Duration inactivityTimeout) {
        if (inactivityTimeout == null || inactivityTimeout.isNegative() || inactivityTimeout.isZero()) {
            throw new IllegalArgumentException("Период неактивности должен быть положительным.");
        }
        this.inactivityTimeout = inactivityTimeout;
    }

    public boolean closeIfInactive(TransportationOrder order, LocalDateTime now) {
        if (order == null || now == null) {
            throw new IllegalArgumentException("Заявка и текущее время обязательны.");
        }
        if (!order.isActive()) {
            return false;
        }
        if (now.isBefore(order.getLastActivityAt())) {
            throw new IllegalArgumentException("Текущее время раньше последней активности.");
        }
        if (Duration.between(order.getLastActivityAt(), now).compareTo(inactivityTimeout) < 0) {
            return false;
        }
        order.closeForInactivity(now);
        return true;
    }

    public void complete(TransportationOrder order, LocalDateTime now) {
        if (order == null) {
            throw new IllegalArgumentException("Заявка не задана.");
        }
        order.complete(now);
    }

    public int closeInactiveOrders(TransportationOrderRepository repository, LocalDateTime now) {
        if (repository == null || now == null) {
            throw new IllegalArgumentException("Репозиторий и текущее время обязательны.");
        }
        var orders = repository.findAll();
        for (TransportationOrder order : orders) {
            if (order.isActive() && now.isBefore(order.getLastActivityAt())) {
                throw new IllegalArgumentException("Текущее время раньше последней активности.");
            }
        }
        int closed = 0;
        for (TransportationOrder order : orders) {
            if (closeIfInactive(order, now)) {
                repository.save(order);
                closed++;
            }
        }
        return closed;
    }
}