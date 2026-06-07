package DayLog;

import java.util.List;

public class StorageManager {

    private static final HabitDAO habitDAO = new HabitDAO();
    private static final EventDAO eventDAO = new EventDAO();

    public static void saveEvents(List<CalendarEvent> events) {
        eventDAO.saveAll(events);
    }

    public static void loadEvents(CalendarManager manager) {
        for (CalendarEvent event : eventDAO.findAll()) {
            manager.addEventObject(event);
        }
    }

    public static void saveHabits(List<Habit> habits) {
        habitDAO.saveAll(habits);
    }

    public static void loadHabits(HabitManager manager) {
        for (Habit habit : habitDAO.findAll()) {
            manager.addHabitObject(habit);
        }
    }
}
