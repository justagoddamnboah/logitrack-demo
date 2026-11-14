package ActiveRecord;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Driver {
    private final int id;
    private final String fullName;
    private boolean isActive;
    private final List<ShiftSession> schedule = new ArrayList<>();

    public Driver(int id, String fullName, boolean isActive) {
        this.id = id;
        this.fullName = fullName;
        this.isActive = isActive;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void addShiftSession(ShiftSession session) {
        for (ShiftSession s : schedule) {
            if (s.overlapsWith(session)) {
                throw new IllegalArgumentException("Смена пересекается с существующей сменой.");
            }
        }
        schedule.add(session);
    }

    public List<ShiftSession> getShiftsForDate(LocalDateTime date) {
        List<ShiftSession> shiftsForDate = new ArrayList<>();
        for (ShiftSession s : schedule) {
            if (s.isOnDate(date)) {
                shiftsForDate.add(s);
            }
        }
        return shiftsForDate;
    }

    public boolean isAvailableAt(LocalDateTime dateTime) {
        for (ShiftSession s : schedule) {
            if (s.isDuring(dateTime)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return "Driver{id=" + id + ", fullName='" + fullName + '\'' + ", isActive=" + isActive + '}';
    }
}