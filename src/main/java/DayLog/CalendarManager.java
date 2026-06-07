package DayLog;

import static DayLog.DayLog.DATE_FORMAT;
import java.time.LocalDate;
import java.util.*;

public class CalendarManager {

    private final List<CalendarEvent> events = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public void addEventObject(CalendarEvent e) {
        events.add(e);
    }

    public void addEvent(String title, LocalDate date, String description) {
        validateEventFields(title, description);
        events.add(new CalendarEvent(title.trim(), date, description == null ? "" : description.trim()));
    }

    public void editEvent(int index, String title, String description) {
        if (index < 0 || index >= events.size()) {
            throw new IllegalArgumentException("Invalid event selection.");
        }

        validateEventFields(title, description);
        CalendarEvent event = events.get(index);
        event.setTitle(title.trim());
        event.setDescription(description == null ? "" : description.trim());
    }

    private void validateEventFields(String title, String description) {
        ValidationResult titleResult = InputValidator.validateEventTitle(title);
        if (!titleResult.isValid()) {
            throw new IllegalArgumentException(titleResult.getErrorMessage());
        }

        ValidationResult descriptionResult = InputValidator.validateEventDescription(description);
        if (!descriptionResult.isValid()) {
            throw new IllegalArgumentException(descriptionResult.getErrorMessage());
        }
    }

    public void deleteEvent(int index) {
        if (index >= 0 && index < events.size()) {
            events.remove(index);
        }
    }

    public List<CalendarEvent> getEventsForDate(LocalDate date) {
        return events.stream()
                .filter(e -> e.getDate().equals(date))
                .sorted(Comparator.comparing(CalendarEvent::getDate))
                .toList();
    }

    public List<CalendarEvent> getEventsForMonth(int month, int year) {
        return events.stream()
                .filter(e -> e.getDate().getMonthValue() == month
                && e.getDate().getYear() == year)
                .sorted(Comparator.comparing(CalendarEvent::getDate))
                .toList();
    }

    public List<CalendarEvent> getEventsForYear(int year) {
        return events.stream()
                .filter(e -> e.getDate().getYear() == year)
                .sorted(Comparator.comparing(CalendarEvent::getDate))
                .toList();
    }

    public List<CalendarEvent> getAllEvents() {
        events.sort(Comparator.comparing(CalendarEvent::getDate));
        return events;
    }

    public void clearEvents() {
        events.clear();
    }

    public void addEventPrompt() {
        System.out.print("Title: ");
        String title = scanner.nextLine();

        System.out.print("Date (DD-MM-YYYY): ");
        String dateInput = scanner.nextLine();

        System.out.print("Description: ");
        String desc = scanner.nextLine();

        try {
            LocalDate date = InputValidator.parseDate(dateInput);
            addEvent(title, date, desc);
            System.out.println("Event added successfully.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void viewEventsMenu() {
        System.out.println("1. View All Events");
        System.out.println("2. View by Date");

        try {
            int c = Integer.parseInt(scanner.nextLine().trim());
            if (c == 1) {
                printAllEvents();
            } else if (c == 2) {
                viewByDateWithBack();
            } else {
                System.out.println("Invalid option.");
            }
        } catch (NumberFormatException ex) {
            System.out.println("Invalid input. Please enter a number.");
        }
    }

    public void viewByDateWithBack() {
        System.out.print("Enter date (DD-MM-YYYY) or 0 to back: ");
        String in = scanner.nextLine().trim();
        if (in.equals("0")) {
            return;
        }

        try {
            LocalDate date = InputValidator.parseDate(in);
            printEventsForDate(date);
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void editEventWithBack() {
        printAllEvents();
        if (events.isEmpty()) {
            return;
        }

        System.out.print("Select an even number to edit, or enter 0 to go back: ");
        int idx = readMenuChoice();
        if (idx == 0) {
            return;
        }
        if (idx < 1 || idx > events.size()) {
            System.out.println("Invalid event number.");
            return;
        }

        System.out.print("New title: ");
        String title = scanner.nextLine();

        System.out.print("New description: ");
        String description = scanner.nextLine();

        try {
            editEvent(idx - 1, title, description);
            System.out.println("Event updated successfully.");
            printAllEvents();
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void deleteEventWithBack() {
        printAllEvents();
        if (events.isEmpty()) {
            return;
        }

        System.out.print("Select an even number to delete, or enter 0 to go back: ");
        int idx = readMenuChoice();
        if (idx == 0) {
            return;
        }
        if (idx < 1 || idx > events.size()) {
            System.out.println("Invalid event number.");
            return;
        }

        events.remove(idx - 1);
        System.out.println("Event deleted successfully.");
        printAllEvents();
    }

    private int readMenuChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    public void printAllEvents() {
        events.sort(Comparator.comparing(CalendarEvent::getDate));
        printEventTable(events);
    }

    public void printEventsForDate(LocalDate date) {
        List<CalendarEvent> filtered = events.stream()
                .filter(e -> e.getDate().equals(date))
                .sorted(Comparator.comparing(CalendarEvent::getDate))
                .toList();

        if (filtered.isEmpty()) {
            System.out.println("No events found for "
                    + date.format(DayLog.DATE_FORMAT)
                    + " (" + date.getDayOfWeek() + ").");
        } else {
            printEventTable(filtered);
        }
    }

    private void printEventTable(List<CalendarEvent> events) {
        if (events.isEmpty()) {
            System.out.println("No events to display.");
            return;
        }

        System.out.printf("%-4s %-12s %-10s %-20s %-30s%n",
                "No", "Date", "Day", "Title", "Description");
        System.out.println("--------------------------------------------------------------------------");

        for (int i = 0; i < events.size(); i++) {
            CalendarEvent e = events.get(i);

            System.out.printf("%-4d %-12s %-10s %-20s %-30s%n",
                    i + 1,
                    e.getDate().format(DayLog.DATE_FORMAT),
                    e.getDate().getDayOfWeek(),
                    e.getTitle(),
                    e.getDescription());
        }
    }

    public void monthlyOverview() {
        System.out.print("Enter month and year (MM-YYYY): ");
        String input = scanner.nextLine();

        ValidationResult result = InputValidator.validateMonthYear(input);
        if (!result.isValid()) {
            System.out.println("Error: " + result.getErrorMessage());
            return;
        }

        int[] monthAndYear = InputValidator.parseMonthYear(input);
        int month = monthAndYear[0];
        int year = monthAndYear[1];

        List<CalendarEvent> filtered = getEventsForMonth(month, year);

        if (filtered.isEmpty()) {
            System.out.println("No events found for "
                    + String.format("%02d-%d", month, year) + ".");
        } else {
            printEventTable(filtered);
        }
    }

    public void yearlyOverview() {
        System.out.print("Enter year (YYYY): ");
        String input = scanner.nextLine();

        ValidationResult result = InputValidator.validateYearText(input);
        if (!result.isValid()) {
            System.out.println("Error: " + result.getErrorMessage());
            return;
        }

        int year = InputValidator.parseYear(input);
        List<CalendarEvent> filtered = getEventsForYear(year);

        if (filtered.isEmpty()) {
            System.out.println("No events found for year " + year + ".");
        } else {
            printEventTable(filtered);
        }
    }
}
