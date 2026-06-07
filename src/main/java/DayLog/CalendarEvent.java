package DayLog;

import java.time.LocalDate;

public class CalendarEvent {

    private int id = -1;
    private String title;
    private LocalDate date;
    private String description;

    public CalendarEvent(String title, LocalDate date, String description) {
        this.title = title;
        this.date = date;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String toFileString() {
        return title + "|" + date + "|" + description;
    }

    public static CalendarEvent fromFileString(String line) {
        String[] p = line.split("\\|");
        return new CalendarEvent(
                p[0],
                LocalDate.parse(p[1]),
                p[2]
        );
    }

    @Override
    public String toString() {
        return title + " - " + description;
    }
}
