package CarRentalSim.Database;

import java.sql.*;

/**
 * Data Access Object for Rental records
 */
public class RentalRecordDAO {
    private DatabaseManager dbManager;

    public RentalRecordDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Creates a new rental record
     */
    public int saveRentalRecord(int simulationId, int customerId, String carLicensePlate,
                                 int rentalDay, int duration, double baseCost, 
                                 double nightlyCost, double totalCost, String extras) throws SQLException {
        String sql = "INSERT INTO rental_records (simulation_id, customer_id, car_license_plate, " +
                "rental_day, duration, base_cost, nightly_cost, total_cost, extras, return_day) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = dbManager.prepareStatementWithKeys(sql);
        stmt.setInt(1, simulationId);
        stmt.setInt(2, customerId);
        stmt.setString(3, carLicensePlate);
        stmt.setInt(4, rentalDay);
        stmt.setInt(5, duration);
        stmt.setDouble(6, baseCost);
        stmt.setDouble(7, nightlyCost);
        stmt.setDouble(8, totalCost);
        stmt.setString(9, extras);
        stmt.setInt(10, rentalDay + duration);
        stmt.executeUpdate();
        
        ResultSet keys = stmt.getGeneratedKeys();
        if (keys.next()) {
            return keys.getInt(1);
        }
        throw new SQLException("Failed to create rental record");
    }

    /**
     * Marks a rental as returned
     */
    public void updateRentalReturn(int recordId) throws SQLException {
        String sql = "UPDATE rental_records SET returned = TRUE WHERE record_id = ?";
        PreparedStatement stmt = dbManager.prepareStatement(sql);
        stmt.setInt(1, recordId);
        stmt.executeUpdate();
    }

    /**
     * Gets rentals for a customer
     */
    public ResultSet getRentalsByCustomer(int customerId) throws SQLException {
        String sql = "SELECT * FROM rental_records WHERE customer_id = " + customerId;
        return dbManager.executeQuery(sql);
    }

    /**
     * Gets rentals for a specific day
     */
    public ResultSet getRentalsByDay(int simulationId, int day) throws SQLException {
        String sql = "SELECT * FROM rental_records WHERE simulation_id = " + 
                     simulationId + " AND rental_day = " + day;
        return dbManager.executeQuery(sql);
    }

    /**
     * Gets all rentals for a simulation
     */
    public ResultSet getRentalsBySimulation(int simulationId) throws SQLException {
        String sql = "SELECT * FROM rental_records WHERE simulation_id = " + simulationId;
        return dbManager.executeQuery(sql);
    }
}
