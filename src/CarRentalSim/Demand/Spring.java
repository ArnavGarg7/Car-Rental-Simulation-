package CarRentalSim.Demand;

import java.util.HashMap;
import java.util.Map;

/**
 * Spring season - increasing demand
 */
public class Spring implements Season {
    
    @Override
    public String getSeasonName() {
        return "Spring";
    }

    @Override
    public double getDemandMultiplier() {
        return 1.15; // 15% increase in demand
    }

    @Override
    public double getCustomerTypeMultiplier(String customerType) {
        switch (customerType) {
            case "CasualCustomer": return 1.2;   // 20% more casual customers
            case "RegularCustomer": return 1.1;  // 10% more regular customers
            case "BusinessCustomer": return 1.0; // Normal business customers
            default: return 1.0;
        }
    }

    @Override
    public double getDurationMultiplier() {
        return 1.1; // 10% longer rentals
    }

    @Override
    public Map<String, Double> getCarTypePreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("SUV", 1.1);
        preferences.put("Minivan", 1.2);
        preferences.put("Luxury", 1.0);
        preferences.put("Standard", 1.0);
        preferences.put("Economy", 1.2); // More demand for economy cars
        return preferences;
    }

    @Override
    public Map<String, Double> getExtraPreferences() {
        Map<String, Double> preferences = new HashMap<>();
        preferences.put("CarSeat", 1.2);
        preferences.put("SatelliteRadio", 1.1);
        preferences.put("GPS", 1.0);
        return preferences;
    }
}
