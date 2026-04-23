package CarRentalSim.Demand;

import java.util.HashMap;
import java.util.Map;

/**
 * Summer season - peak travel season
 */
public class Summer implements Season {
    
    @Override
    public String getSeasonName() {
        return "Summer";
    }

    @Override
    public double getDemandMultiplier() {
        return 1.4; // 40% increase in demand
    }

    @Override
    public double getCustomerTypeMultiplier(String customerType) {
        switch (customerType) {
            case "CasualCustomer": return 1.5;   // 50% more casual customers
            case "RegularCustomer": return 1.2;  // 20% more regular customers
            case "BusinessCustomer": return 0.8; // 20% fewer business customers
            default: return 1.0;
        }
    }

    @Override
    public double getDurationMultiplier() {
        return 1.3; // 30% longer rentals
    }

    @Override
    public Map<String, Double> getCarTypePreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("SUV", 1.3);
        preferences.put("Minivan", 1.4);
        preferences.put("Luxury", 1.2);
        preferences.put("Standard", 1.0);
        preferences.put("Economy", 0.9);
        return preferences;
    }

    @Override
    public Map<String, Double> getExtraPreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("CarSeat", 1.5);
        preferences.put("SatelliteRadio", 1.2);
        preferences.put("GPS", 1.0);
        return preferences;
    }
}
