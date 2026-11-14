package ActiveRecord;

import java.time.LocalDateTime;

public class ShiftSession {
    private final LocalDateTime start;
    private final LocalDateTime end;

    public ShiftSession(LocalDateTime start, LocalDateTime end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Время окончания смены не может быть раньше времени начала.");
        }
        this.start = start;
        this.end = end;
    }

    public boolean overlapsWith(ShiftSession other) {
        return !this.end.isBefore(other.start) && !this.start.isAfter(other.end);
    }

    public boolean isOnDate(LocalDateTime date) {
        return start.toLocalDate().equals(date.toLocalDate());
    }

    public boolean isDuring(LocalDateTime dateTime) {
        return !dateTime.isBefore(start) && !dateTime.isAfter(end);
    }

    @Override
    public String toString() {
        return "ShiftSession{start=" + start + ", end=" + end + '}';
    }
}