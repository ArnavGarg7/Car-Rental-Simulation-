package CarRentalSim.Database;

import java.sql.*;

/**
 * Data Access Object for Daily Statistics
 */
public class DailyStatsDAO {
    private DatabaseManager dbManager;

    public DailyStatsDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Saves daily statistics
     */
    public void saveDailyStats(int simulationId, int day, double dailyRevenue, 
                               int carsAvailable, int carsRented, 
                               int rentalsProcessed, int returnsProcessed) throws SQLException {
        String sql = "INSERT INTO daily_stats (simulation_id, day, daily_revenue, cars_available, " +
                "cars_rented, rentals_processed, returns_processed) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = dbManager.prepareStatement(sql);
        stmt.setInt(1, simulationId);
        stmt.setInt(2, day);
        stmt.setDouble(3, dailyRevenue);
        stmt.setInt(4, carsAvailable);
        stmt.setInt(5, carsRented);
        stmt.setInt(6, rentalsProcessed);
        stmt.setInt(7, returnsProcessed);
        stmt.executeUpdate();
    }

    /**
     * Gets stats for a specific day
     */
    public ResultSet getStatsByDay(int simulationId, int day) throws SQLException {
        String sql = "SELECT * FROM daily_stats WHERE simulation_id = " + 
                     simulationId + " AND day = " + day;
        return dbManager.executeQuery(sql);
    }

    /**
     * Gets all stats for a simulation
     */
    public ResultSet getStatsBySimulation(int simulationId) throws SQLException {
        String sql = "SELECT * FROM daily_stats WHERE simulation_id = " + 
                     simulationId + " ORDER BY day";
        return dbManager.executeQuery(sql);
    }
}
