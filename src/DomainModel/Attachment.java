package DomainModel;

public final class Attachment {
    private final String title;
    private final String location;

    public Attachment(String title, String location) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя файла не задано");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Расположение файла не задано");
        }
        this.title = title.trim();
        this.location = location.trim();
    }

    public String getTitle() {
        return title;
    }
    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return title + " (" + location + ")";
    }
}