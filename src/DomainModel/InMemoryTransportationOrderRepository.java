package DomainModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InMemoryTransportationOrderRepository implements TransportationOrderRepository {
    private final Map<Integer, TransportationOrder> orders = new LinkedHashMap<>();

    @Override
    public void save(TransportationOrder order) {
        if (order == null) {
            throw new IllegalArgumentException("Нельзя сохранить пустую заявку");
        }
        orders.put(order.getId(), order);
    }

    @Override
    public TransportationOrder findById(int id) {
        return orders.get(id);
    }

    @Override
    public List<TransportationOrder> findAll() {
        return List.copyOf(orders.values());
    }
}