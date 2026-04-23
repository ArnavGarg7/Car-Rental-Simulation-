package CarRentalSim.Database;

import java.sql.*;

/**
 * Manages database connection and schema initialization
 */
public class DatabaseManager {
    private Connection connection;
    private String databasePath;
    private static DatabaseManager instance;

    public DatabaseManager(String databasePath) {
        this.databasePath = databasePath;
    }

    public static DatabaseManager getInstance(String databasePath) {
        if (instance == null) {
            instance = new DatabaseManager(databasePath);
        }
        return instance;
    }

    /**
     * Establishes connection to SQLite database
     */
    public void connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + databasePath);
            System.out.println("Database connected: " + databasePath);
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found", e);
        }
    }

    /**
     * Closes database connection
     */
    public void disconnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
            System.out.println("Database disconnected");
        }
    }

    /**
     * Returns the active connection
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Initializes database schema with all required tables
     */
    public void initializeSchema() throws SQLException {
        createSimulationsTable();
        createCustomersTable();
        createCarsTable();
        createRentalRecordsTable();
        createDailyStatsTable();
        System.out.println("Database schema initialized");
    }

    private void createSimulationsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS simulations (" +
                "simulation_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "start_timestamp DATETIME NOT NULL, " +
                "end_timestamp DATETIME, " +
                "total_days INTEGER, " +
                "total_revenue REAL, " +
                "status VARCHAR(20))";
        executeUpdate(sql);
    }

    private void createCustomersTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS customers (" +
                "customer_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "simulation_id INTEGER, " +
                "customer_type VARCHAR(20), " +
                "total_rentals INTEGER DEFAULT 0, " +
                "total_spent REAL DEFAULT 0, " +
                "loyalty_tier VARCHAR(20) DEFAULT 'NEW', " +
                "FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id))";
        executeUpdate(sql);
    }

    private void createCarsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS cars (" +
                "car_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "license_plate VARCHAR(10) UNIQUE NOT NULL, " +
                "car_type VARCHAR(20), " +
                "base_cost REAL, " +
                "nightly_cost REAL, " +
                "total_rentals INTEGER DEFAULT 0, " +
                "total_revenue REAL DEFAULT 0)";
        executeUpdate(sql);
    }

    private void createRentalRecordsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS rental_records (" +
                "record_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "simulation_id INTEGER, " +
                "customer_id INTEGER, " +
                "car_license_plate VARCHAR(10), " +
                "rental_day INTEGER, " +
                "return_day INTEGER, " +
                "duration INTEGER, " +
                "base_cost REAL, " +
                "nightly_cost REAL, " +
                "total_cost REAL, " +
                "extras TEXT, " +
                "returned BOOLEAN DEFAULT FALSE, " +
                "FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id), " +
                "FOREIGN KEY (customer_id) REFERENCES customers(customer_id))";
        executeUpdate(sql);
    }

    private void createDailyStatsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS daily_stats (" +
                "stat_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "simulation_id INTEGER, " +
                "day INTEGER, " +
                "daily_revenue REAL, " +
                "cars_available INTEGER, " +
                "cars_rented INTEGER, " +
                "rentals_processed INTEGER, " +
                "returns_processed INTEGER, " +
                "FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id))";
        executeUpdate(sql);
    }

    /**
     * Executes an SQL query that returns results
     */
    public ResultSet executeQuery(String sql) throws SQLException {
        Statement statement = connection.createStatement();
        return statement.executeQuery(sql);
    }

    /**
     * Executes an SQL update/insert/delete statement
     */
    public int executeUpdate(String sql) throws SQLException {
        Statement statement = connection.createStatement();
        return statement.executeUpdate(sql);
    }

    /**
     * Prepares a statement for parameterized queries
     */
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        return connection.prepareStatement(sql);
    }

    /**
     * Prepares a statement and returns generated keys
     */
    public PreparedStatement prepareStatementWithKeys(String sql) throws SQLException {
        return connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }
}
