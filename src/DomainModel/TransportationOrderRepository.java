package DomainModel;

import java.util.List;

public interface TransportationOrderRepository {
    void save(TransportationOrder order);
    TransportationOrder findById(int id);
    List<TransportationOrder> findAll();
}