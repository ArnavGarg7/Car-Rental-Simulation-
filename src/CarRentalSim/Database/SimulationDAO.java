package CarRentalSim.Database;

import java.sql.*;

/**
 * Data Access Object for Simulation records
 */
public class SimulationDAO {
    private DatabaseManager dbManager;

    public SimulationDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Creates a new simulation record
     * @return simulation ID
     */
    public int createSimulation() throws SQLException {
        String sql = "INSERT INTO simulations (start_timestamp, status) VALUES (datetime('now'), 'running')";
        PreparedStatement stmt = dbManager.prepareStatementWithKeys(sql);
        stmt.executeUpdate();
        
        ResultSet keys = stmt.getGeneratedKeys();
        if (keys.next()) {
            return keys.getInt(1);
        }
        throw new SQLException("Failed to create simulation record");
    }

    /**
     * Updates simulation with final statistics
     */
    public void updateSimulation(int simulationId, int totalDays, double totalRevenue, String status) throws SQLException {
        String sql = "UPDATE simulations SET end_timestamp = datetime('now'), " +
                "total_days = ?, total_revenue = ?, status = ? WHERE simulation_id = ?";
        PreparedStatement stmt = dbManager.prepareStatement(sql);
        stmt.setInt(1, totalDays);
        stmt.setDouble(2, totalRevenue);
        stmt.setString(3, status);
        stmt.setInt(4, simulationId);
        stmt.executeUpdate();
    }

    /**
     * Retrieves simulation by ID
     */
    public ResultSet getSimulation(int simulationId) throws SQLException {
        String sql = "SELECT * FROM simulations WHERE simulation_id = " + simulationId;
        return dbManager.executeQuery(sql);
    }

    /**
     * Gets all simulations
     */
    public ResultSet getAllSimulations() throws SQLException {
        String sql = "SELECT * FROM simulations ORDER BY simulation_id DESC";
        return dbManager.executeQuery(sql);
    }
}
