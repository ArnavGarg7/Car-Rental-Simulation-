package CarRentalSim.Pricing;

import CarRentalSim.Cars.Car;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;

/**
 * Composite pricing strategy - combines multiple strategies
 * Applies each strategy in sequence, accumulating effects
 */
public class CompositePricingStrategy implements PricingStrategy {
    private boolean useDynamic;
    private boolean useTiered;
    private boolean useSurge;
    
    private DynamicPricingStrategy dynamicStrategy;
    private TieredPricingStrategy tieredStrategy;
    private SurgePricingStrategy surgeStrategy;

    public CompositePricingStrategy(boolean useDynamic, boolean useTiered, boolean useSurge) {
        this.useDynamic = useDynamic;
        this.useTiered = useTiered;
        this.useSurge = useSurge;
        
        if (useDynamic) dynamicStrategy = new DynamicPricingStrategy();
        if (useTiered) tieredStrategy = new TieredPricingStrategy();
        if (useSurge) surgeStrategy = new SurgePricingStrategy();
    }

    @Override
    public double calculateRentalCost(Car car, int duration, Customer customer, Store store, int day) {
        // Start with base cost
        double baseCost = car.getCost() + (car.getNightlyCost() * duration);
        
        // Apply each multiplier
        double totalMultiplier = 1.0;
        
        // Dynamic pricing multiplier (based on demand)
        if (useDynamic) {
            double dynamicCost = dynamicStrategy.calculateRentalCost(car, duration, customer, store, day);
            totalMultiplier *= (dynamicCost / baseCost);
        }
        
        // Surge pricing multiplier (weekends/holidays)
        if (useSurge) {
            double surgeCost = surgeStrategy.calculateRentalCost(car, duration, customer, store, day);
            totalMultiplier *= (surgeCost / baseCost);
        }
        
        // Apply combined multipliers
        double finalCost = baseCost * totalMultiplier;
        
        // Tiered discounts applied last (to final price)
        if (useTiered) {
            finalCost = tieredStrategy.calculateRentalCost(car, duration, customer, store, day) * totalMultiplier;
        }
        
        return finalCost;
    }
}
