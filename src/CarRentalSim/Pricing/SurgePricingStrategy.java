package CarRentalSim.Pricing;

import CarRentalSim.Cars.Car;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;
import java.util.HashSet;
import java.util.Set;

/**
 * Surge pricing for peak periods (weekends, holidays)
 */
public class SurgePricingStrategy implements PricingStrategy {
    private double weekendMultiplier = 1.2;  // 20% increase on weekends
    private double holidayMultiplier = 1.5;  // 50% increase on holidays
    private Set<Integer> holidayDays;
    
    public SurgePricingStrategy() {
        this.holidayDays = new HashSet<>();
        // Default holidays
        holidayDays.add(5);
        holidayDays.add(15);
        holidayDays.add(25);
    }

    public SurgePricingStrategy(double weekendMult, double holidayMult, Set<Integer> holidays) {
        this.weekendMultiplier = weekendMult;
        this.holidayMultiplier = holidayMult;
        this.holidayDays = holidays != null ? holidays : new HashSet<>();
    }

    @Override
    public double calculateRentalCost(Car car, int duration, Customer customer, Store store, int day) {
        double baseCost = car.getCost() + (car.getNightlyCost() * duration);
        
        double multiplier = 1.0;
        
        // Check if it's a holiday
        if (holidayDays.contains(day)) {
            multiplier = holidayMultiplier;
        }
        // Check if it's a weekend (every 6th and 7th day in a week pattern)
        else if (isWeekend(day)) {
            multiplier = weekendMultiplier;
        }
        
        return baseCost * multiplier;
    }

    private boolean isWeekend(int day) {
        int dayOfWeek = day % 7;
        return dayOfWeek == 6 || dayOfWeek == 0; // Saturday or Sunday
    }

    public void addHoliday(int day) {
        holidayDays.add(day);
    }
}
