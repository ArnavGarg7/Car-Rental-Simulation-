package CarRentalSim.Demand;

import java.util.Random;

/**
 * DemandManager - manages seasonal demand and events
 */
public class DemandManager {
    private EventCalendar eventCalendar;
    private Random random;

    public DemandManager() {
        this.eventCalendar = new EventCalendar();
        this.random = new Random();
    }

    /**
     * Gets the current season based on day number
     */
    public Season getCurrentSeason(int day) {
        // Divide 365 days into 4 seasons
        int dayOfYear = day % 365;
        
        if (dayOfYear <= 90) {
            return new Summer();
        } else if (dayOfYear <= 180) {
            return new Fall();
        } else if (dayOfYear <= 270) {
            return new Winter();
        } else {
            return new Spring();
        }
    }

    /**
     * Gets total demand multiplier (season + events)
     */
    public double getDemandMultiplier(int day) {
        Season season = getCurrentSeason(day);
        double multiplier = season.getDemandMultiplier();
        
        // Check for special events
        if (eventCalendar.isEventActive(day)) {
            EventCalendar.Event event = eventCalendar.getActiveEvent(day);
            if (event != null) {
                multiplier *= event.demandMultiplier;
            }
        }
        
        return multiplier;
    }

    /**
     * Determines if a customer should be active on this day
     */
    public boolean shouldCustomerBeActive(String customerType, int day) {
        Season season = getCurrentSeason(day);
        double customerMultiplier = season.getCustomerTypeMultiplier(customerType);
        double demandMultiplier = getDemandMultiplier(day);
        
        // Combine both multipliers
        double totalMultiplier = customerMultiplier * (demandMultiplier / season.getDemandMultiplier());
        
        // Probability-based activation
        return random.nextDouble() < Math.min(totalMultiplier, 1.5);
    }

    /**
     * Adjusts rental duration based on season
     */
    public int getAdjustedDuration(int baseDuration, int day) {
        Season season = getCurrentSeason(day);
        double multiplier = season.getDurationMultiplier();
        
        int adjustedDuration = (int) Math.round(baseDuration * multiplier);
        return Math.max(1, adjustedDuration); // At least 1 day
    }

    public EventCalendar getEventCalendar() {
        return eventCalendar;
    }

    public void setEventCalendar(EventCalendar calendar) {
        this.eventCalendar = calendar;
    }
}
