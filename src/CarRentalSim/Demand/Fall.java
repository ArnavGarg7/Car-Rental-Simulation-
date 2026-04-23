package CarRentalSim.Demand;

import java.util.HashMap;
import java.util.Map;

/**
 * Fall season - moderate demand (baseline)
 */
public class Fall implements Season {
    
    @Override
    public String getSeasonName() {
        return "Fall";
    }

    @Override
    public double getDemandMultiplier() {
        return 1.0; // Baseline demand
    }

    @Override
    public double getCustomerTypeMultiplier(String customerType) {
        switch (customerType) {
            case "CasualCustomer": return 1.0;
            case "RegularCustomer": return 1.0;
            case "BusinessCustomer": return 1.2; // 20% more business customers
            default: return 1.0;
        }
    }

    @Override
    public double getDurationMultiplier() {
        return 1.0; // Standard duration
    }

    @Override
    public Map<String, Double> getCarTypePreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("SUV", 1.0);
        preferences.put("Minivan", 1.0);
        preferences.put("Luxury", 1.0);
        preferences.put("Standard", 1.0);
        preferences.put("Economy", 1.0);
        return preferences;
    }

    @Override
    public Map<String, Double> getExtraPreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("CarSeat", 1.0);
        preferences.put("SatelliteRadio", 1.0);
        preferences.put("GPS", 1.0);
        return preferences;
    }
}
