package DomainModel;

public class Order {
    private final String title;
    private final int durationInHours;

    public Order(String title, int durationInHours) {
        this.title = title;
        this.durationInHours = durationInHours;
    }

    @Override
    public String toString() {
        return "Order{title='" + title + '\'' + ", durationInHours=" + durationInHours + '}';
    }
}