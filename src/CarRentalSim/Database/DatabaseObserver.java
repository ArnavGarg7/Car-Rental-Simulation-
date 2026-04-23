package CarRentalSim.Database;

import CarRentalSim.Observer;
import CarRentalSim.Simulator;
import CarRentalSim.Store.Store;
import CarRentalSim.Cars.Car;

import java.sql.SQLException;

/**
 * DatabaseObserver - Observes Store and persists data to database
 */
public class DatabaseObserver implements Observer {
    private Store store;
    private DatabaseManager dbManager;
    private int simulationId;
    private DailyStatsDAO statsDAO;
    
    // Track daily activities
    private int dailyRentalsProcessed;
    private int dailyReturnsProcessed;

    public DatabaseObserver(DatabaseManager dbManager, int simulationId) {
        this.dbManager = dbManager;
        this.simulationId = simulationId;
        this.statsDAO = new DailyStatsDAO(dbManager);
        this.dailyRentalsProcessed = 0;
        this.dailyReturnsProcessed = 0;
    }

    public void startObserving(Store store) {
        this.store = store;
        this.store.registerObserver(this);
    }

    public void finishObserving() {
        this.store.removeObserver(this);
        this.store = null;
    }

    /**
     * Called when store opens or closes
     */
    @Override
    public void update() {
        if (!store.isOpen()) {
            // Store closed - save daily stats
            saveDailyStats();
            resetDailyCounters();
        }
    }

    /**
     * Called when a rental is processed
     */
    public void recordRental() {
        dailyRentalsProcessed++;
    }

    /**
     * Called when a return is processed
     */
    public void recordReturn() {
        dailyReturnsProcessed++;
    }

    /**
     * Saves daily statistics to database
     */
    private void saveDailyStats() {
        try {
            int day = Simulator.getCurrentDay();
            double dailyRevenue = store.getDailyRevenue();
            int carsAvailable = store.getCarsAvailable().size();
            int carsRented = 24 - carsAvailable; // Total cars minus available
            
            statsDAO.saveDailyStats(simulationId, day, dailyRevenue, 
                                   carsAvailable, carsRented, 
                                   dailyRentalsProcessed, dailyReturnsProcessed);
        } catch (SQLException e) {
            System.err.println("Error saving daily stats: " + e.getMessage());
        }
    }

    private void resetDailyCounters() {
        dailyRentalsProcessed = 0;
        dailyReturnsProcessed = 0;
    }
}
