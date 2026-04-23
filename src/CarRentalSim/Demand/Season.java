package CarRentalSim.Demand;

import java.util.Map;

/**
 * Interface for seasonal behavior patterns
 */
public interface Season {
    String getSeasonName();
    double getDemandMultiplier();
    double getCustomerTypeMultiplier(String customerType);
    double getDurationMultiplier();
    Map<String, Double> getCarTypePreferences();
    Map<String, Double> getExtraPreferences();
}
