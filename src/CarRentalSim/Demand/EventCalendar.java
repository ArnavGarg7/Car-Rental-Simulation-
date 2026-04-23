package CarRentalSim.Demand;

import java.util.HashMap;
import java.util.Map;

/**
 * Event Calendar - manages special events and holidays
 */
public class EventCalendar {
    private Map<Integer, Event> events;

    public EventCalendar() {
        this.events = new HashMap<>();
        initializeDefaultEvents();
    }

    private void initializeDefaultEvents() {
        // Add some default events
        addEvent(5, new Event("Spring Break", 1.6, 7));
        addEvent(15, new Event("Summer Vacation Start", 1.8, 5));
        addEvent(25, new Event("Holiday Week", 1.9, 7));
    }

    public void addEvent(int day, Event event) {
        events.put(day, event);
    }

    public Event getEvent(int day) {
        return events.get(day);
    }

    public boolean hasEvent(int day) {
        return events.containsKey(day);
    }

    /**
     * Check if day is within an event period
     */
    public boolean isEventActive(int day) {
        for (Map.Entry<Integer, Event> entry : events.entrySet()) {
            int eventStart = entry.getKey();
            Event event = entry.getValue();
            if (day >= eventStart && day < eventStart + event.duration) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get active event for a given day
     */
    public Event getActiveEvent(int day) {
        for (Map.Entry<Integer, Event> entry : events.entrySet()) {
            int eventStart = entry.getKey();
            Event event = entry.getValue();
            if (day >= eventStart && day < eventStart + event.duration) {
                return event;
            }
        }
        return null;
    }

    /**
     * Event class
     */
    public static class Event {
        public String name;
        public double demandMultiplier;
        public int duration; // Duration in days

        public Event(String name, double demandMultiplier, int duration) {
            this.name = name;
            this.demandMultiplier = demandMultiplier;
            this.duration = duration;
        }
    }
}
