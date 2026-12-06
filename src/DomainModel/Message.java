package DomainModel;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public final class Message {
    private final int id;
    private final OrderParty author;
    private final String text;
    private final LocalDateTime createdAt;
    private final List<Attachment> attachments;
    private boolean acknowledged;

    Message(int id, OrderParty author, String text, List<Attachment> attachments, LocalDateTime createdAt) {
        if (author == null) {
            throw new IllegalArgumentException("Автор сообщения не задан");
        }
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Текст сообщения не задан");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Время сообщения не задано");
        }
        this.id = id;
        this.author = author;
        this.text = text.trim();
        this.createdAt = createdAt;
        List<Attachment> supplied = attachments == null ? Collections.emptyList() : attachments;
        for (Attachment attachment : supplied) {
            if (attachment == null) {
                throw new IllegalArgumentException("Вложение не может быть пустым");
            }
        }
        this.attachments = List.copyOf(supplied);
        this.acknowledged = false;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public OrderParty getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public List<Attachment> getAttachments() {
        return attachments;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    void acknowledge(OrderParty party) {
        if (party == null) {
            throw new IllegalArgumentException("Не задано, кто подтверждает сообщение");
        }
        if (party == author) {
            throw new IllegalStateException("Сообщение подтверждает только противоположная сторона");
        }
        if (acknowledged) {
            throw new IllegalStateException("Сообщение уже подтверждено");
        }
        acknowledged = true;
    }

    @Override
    public String toString() {
        return "Message{id=" + id + ", author=" + author + ", text='" + text + "', attachments=" + attachments +
                ", acknowledged=" + acknowledged + '}';
    }
}