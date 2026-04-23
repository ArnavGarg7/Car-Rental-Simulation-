package CarRentalSim.Pricing;

import CarRentalSim.Cars.Car;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;

/**
 * Strategy interface for different pricing models
 */
public interface PricingStrategy {
    /**
     * Calculates the final cost for a rental
     * @param car The base car being rented
     * @param duration Number of nights
     * @param customer The customer renting
     * @param store Current store state
     * @param day Current simulation day
     * @return Total cost
     */
    double calculateRentalCost(Car car, int duration, Customer customer, Store store, int day);
}
