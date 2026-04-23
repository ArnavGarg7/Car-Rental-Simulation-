package CarRentalSim.Demand;

import java.util.HashMap;
import java.util.Map;

/**
 * Winter season - low demand
 */
public class Winter implements Season {
    
    @Override
    public String getSeasonName() {
        return "Winter";
    }

    @Override
    public double getDemandMultiplier() {
        return 0.7; // 30% decrease in demand
    }

    @Override
    public double getCustomerTypeMultiplier(String customerType) {
        switch (customerType) {
            case "CasualCustomer": return 0.6;   // 40% fewer casual customers
            case "RegularCustomer": return 0.9;  // 10% fewer regular customers
            case "BusinessCustomer": return 1.3; // 30% more business customers
            default: return 1.0;
        }
    }

    @Override
    public double getDurationMultiplier() {
        return 0.9; // 10% shorter rentals
    }

    @Override
    public Map<String, Double> getCarTypePreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("SUV", 1.4);     // Preference for SUVs in winter
        preferences.put("Minivan", 0.9);
        preferences.put("Luxury", 1.1);
        preferences.put("Standard", 1.0);
        preferences.put("Economy", 0.7); // Less demand for economy
        return preferences;
    }

    @Override
    public Map<String, Double> getExtraPreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("CarSeat", 0.6);         // Fewer families travel
        preferences.put("SatelliteRadio", 0.9);
        preferences.put("GPS", 1.25);            // More GPS needed in winter
        return preferences;
    }
}
