package CarRentalSim.Pricing;

import CarRentalSim.Cars.Car;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;

/**
 * PricingEngine - manages pricing strategy for the simulation
 */
public class PricingEngine {
    private PricingStrategy strategy;

    public PricingEngine() {
        // Default to base pricing
        this.strategy = new BasePricingStrategy();
    }

    public PricingEngine(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Sets the pricing strategy
     */
    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Calculates rental cost using the current strategy
     */
    public double calculateRentalCost(Car car, int duration, Customer customer, Store store, int day) {
        return strategy.calculateRentalCost(car, duration, customer, store, day);
    }

    /**
     * Gets a quote for a potential rental
     */
    public double getQuote(Car car, int duration, Customer customer, Store store, int day) {
        return calculateRentalCost(car, duration, customer, store, day);
    }
}
