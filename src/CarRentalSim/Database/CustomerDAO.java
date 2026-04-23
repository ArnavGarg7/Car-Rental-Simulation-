package CarRentalSim.Database;

import java.sql.*;

/**
 * Data Access Object for Customer records
 */
public class CustomerDAO {
    private DatabaseManager dbManager;

    public CustomerDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Creates a new customer record
     * @return customer ID
     */
    public int createCustomer(int simulationId, String customerType) throws SQLException {
        String sql = "INSERT INTO customers (simulation_id, customer_type) VALUES (?, ?)";
        PreparedStatement stmt = dbManager.prepareStatementWithKeys(sql);
        stmt.setInt(1, simulationId);
        stmt.setString(2, customerType);
        stmt.executeUpdate();
        
        ResultSet keys = stmt.getGeneratedKeys();
        if (keys.next()) {
            return keys.getInt(1);
        }
        throw new SQLException("Failed to create customer record");
    }

    /**
     * Updates customer statistics
     */
    public void updateCustomer(int customerId, int totalRentals, double totalSpent, String loyaltyTier) throws SQLException {
        String sql = "UPDATE customers SET total_rentals = ?, total_spent = ?, loyalty_tier = ? WHERE customer_id = ?";
        PreparedStatement stmt = dbManager.prepareStatement(sql);
        stmt.setInt(1, totalRentals);
        stmt.setDouble(2, totalSpent);
        stmt.setString(3, loyaltyTier);
        stmt.setInt(4, customerId);
        stmt.executeUpdate();
    }

    /**
     * Gets customer by ID
     */
    public ResultSet getCustomer(int customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = " + customerId;
        return dbManager.executeQuery(sql);
    }

    /**
     * Gets all customers for a simulation
     */
    public ResultSet getCustomersBySimulation(int simulationId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE simulation_id = " + simulationId;
        return dbManager.executeQuery(sql);
    }
}
