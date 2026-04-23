package CarRentalSim.Pricing;

import CarRentalSim.Cars.Car;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;

/**
 * Base pricing strategy - simple fixed pricing
 * Base cost + (nightly cost * duration)
 */
public class BasePricingStrategy implements PricingStrategy {
    
    @Override
    public double calculateRentalCost(Car car, int duration, Customer customer, Store store, int day) {
        return car.getCost() + (car.getNightlyCost() * duration);
    }
}
