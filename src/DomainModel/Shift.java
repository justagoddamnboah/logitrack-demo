package DomainModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Shift {
    private final int id;
    private final String name;
    private final List<Order> orders = new ArrayList<>();

    public Shift(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    public void removeOrder(Order order) {
        orders.remove(order);
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    @Override
    public String toString() {
        return "Shift{id=" + id + ", name='" + name + '\'' + ", orders=" + orders + '}';
    }
}