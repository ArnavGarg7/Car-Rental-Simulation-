package CarRentalSim.Pricing;

import CarRentalSim.Cars.Car;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;

/**
 * Dynamic pricing based on demand (car availability)
 * Prices increase when few cars are available
 */
public class DynamicPricingStrategy implements PricingStrategy {
    private double lowDemandThreshold = 0.3;  // 30% utilization
    private double highDemandThreshold = 0.8; // 80% utilization
    private double maxMultiplier = 1.5;       // 50% price increase at peak
    private double minMultiplier = 0.85;      // 15% discount when slow

    public DynamicPricingStrategy() {}

    public DynamicPricingStrategy(double lowThreshold, double highThreshold, 
                                  double maxMult, double minMult) {
        this.lowDemandThreshold = lowThreshold;
        this.highDemandThreshold = highThreshold;
        this.maxMultiplier = maxMult;
        this.minMultiplier = minMult;
    }

    @Override
    public double calculateRentalCost(Car car, int duration, Customer customer, Store store, int day) {
        double baseCost = car.getCost() + (car.getNightlyCost() * duration);
        
        // Calculate demand multiplier based on availability
        int totalCars = 24;
        int availableCars = store.getCarsAvailable().size();
        double utilizationRate = (double)(totalCars - availableCars) / totalCars;
        
        double multiplier = 1.0;
        
        if (utilizationRate >= highDemandThreshold) {
            // High demand - increase price
            double excessDemand = (utilizationRate - highDemandThreshold) / (1.0 - highDemandThreshold);
            multiplier = 1.0 + (maxMultiplier - 1.0) * excessDemand;
        } else if (utilizationRate <= lowDemandThreshold) {
            // Low demand - decrease price
            double underutilization = (lowDemandThreshold - utilizationRate) / lowDemandThreshold;
            multiplier = 1.0 - (1.0 - minMultiplier) * underutilization;
        }
        
        return baseCost * multiplier;
    }
}
