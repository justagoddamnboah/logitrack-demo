package DomainModel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TransportationOrder {
    private final int id;
    private final int clientId;
    private final DeliveryRoute deliveryRoute;
    private final List<Message> messages = new ArrayList<>();
    private OrderStatus status;
    private LocalDateTime lastActivityAt;
    private int nextMessageId = 1;

    public TransportationOrder(int id, int clientId, DeliveryRoute deliveryRoute, LocalDateTime createdAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID заявки должен быть положительным!");
        }
        if (clientId <= 0) {
            throw new IllegalArgumentException("ID клиента должен быть положительным!");
        }
        if (deliveryRoute == null) {
            throw new IllegalArgumentException("Маршрут доставки не задан!");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Время создания заявки не задано!");
        }
        this.id = id;
        this.clientId = clientId;
        this.deliveryRoute = deliveryRoute;
        this.status = OrderStatus.ACTIVE;
        this.lastActivityAt = createdAt;
    }

    public Message addMessage(OrderParty author, String text, List<Attachment> attachments, LocalDateTime at) {
        if (!isActive()) {
            throw new IllegalStateException("Операция доступна только для активной заявки");
        }
        ensureTime(at);

        Message message = new Message(nextMessageId, author, text, attachments, at);
        nextMessageId++;
        messages.add(message);

        lastActivityAt = at;
        return message;
    }

    public void acknowledgeMessage(int messageId, OrderParty party, LocalDateTime at) {
        if (!isActive()) {
            throw new IllegalStateException("Операция доступна только для активной заявки");
        }
        ensureTime(at);
        findMessage(messageId).acknowledge(party);
        lastActivityAt = at;
    }

    public void complete(LocalDateTime at) {
        if (!isActive()) {
            throw new IllegalStateException("Операция доступна только для активной заявки");
        }
        ensureTime(at);
        status = OrderStatus.COMPLETED;
        lastActivityAt = at;
    }

    void closeForInactivity(LocalDateTime at) {
        if (!isActive()) {
            throw new IllegalStateException("Операция доступна только для активной заявки");
        }
        ensureTime(at);
        status = OrderStatus.CLOSED;
    }

    private Message findMessage(int messageId) {
        for (Message message : messages) {
            if (message.getId() == messageId) {
                return message;
            }
        }
        throw new IllegalArgumentException("Сообщение с id " + messageId + " не найдено");
    }

    private void ensureTime(LocalDateTime at) {
        if (at == null) {
            throw new IllegalArgumentException("Время операции не задано");
        }
        if (at.isBefore(lastActivityAt)) {
            throw new IllegalArgumentException("Время операции не может быть раньше последней активности");
        }
    }

    public boolean isActive() {
        return status == OrderStatus.ACTIVE;
    }

    public int getId() {
        return id;
    }

    public int getClientId() {
        return clientId;
    }

    public DeliveryRoute getDeliveryRoute() {
        return deliveryRoute;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getLastActivityAt() {
        return lastActivityAt;
    }

    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    @Override
    public String toString() {
        return "TransportationOrder{id=" + id + ", clientId='" + clientId + "', route=" + deliveryRoute +
                ", status=" + status + ", messages=" + messages.size() + '}';
    }
}