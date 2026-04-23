package CarRentalSim.Pricing;

import CarRentalSim.Cars.Car;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;

/**
 * Tiered pricing with loyalty discounts
 * Customers get discounts based on rental history
 */
public class TieredPricingStrategy implements PricingStrategy {
    
    // Loyalty tier thresholds and discounts
    private static final int BRONZE_THRESHOLD = 3;
    private static final int SILVER_THRESHOLD = 7;
    private static final int GOLD_THRESHOLD = 15;
    
    private static final double BRONZE_DISCOUNT = 0.05; // 5%
    private static final double SILVER_DISCOUNT = 0.10; // 10%
    private static final double GOLD_DISCOUNT = 0.15;   // 15%

    @Override
    public double calculateRentalCost(Car car, int duration, Customer customer, Store store, int day) {
        double baseCost = car.getCost() + (car.getNightlyCost() * duration);
        
        // Determine discount based on loyalty tier
        double discount = 0.0;
        int totalRentals = customer.getTotalRentals();
        
        if (totalRentals >= GOLD_THRESHOLD) {
            discount = GOLD_DISCOUNT;
            if (!customer.getLoyaltyTier().equals("GOLD")) {
                customer.setLoyaltyTier("GOLD");
            }
        } else if (totalRentals >= SILVER_THRESHOLD) {
            discount = SILVER_DISCOUNT;
            if (!customer.getLoyaltyTier().equals("SILVER")) {
                customer.setLoyaltyTier("SILVER");
            }
        } else if (totalRentals >= BRONZE_THRESHOLD) {
            discount = BRONZE_DISCOUNT;
            if (!customer.getLoyaltyTier().equals("BRONZE")) {
                customer.setLoyaltyTier("BRONZE");
            }
        }
        
        return baseCost * (1.0 - discount);
    }
}
