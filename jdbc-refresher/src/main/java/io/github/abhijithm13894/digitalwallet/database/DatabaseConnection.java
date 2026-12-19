package io.github.abhijithm13894.digitalwallet.database;

import io.github.abhijithm13894.digitalwallet.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private final DatabaseConfig databaseConfig;

    // Constructor
    public DatabaseConnection(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    // Establish database connection
    public Connection getConnection() throws SQLException {
        String url = "jdbc:postgresql://" + databaseConfig.getHost() + ":" + databaseConfig.getPort() + "/" + databaseConfig.getDatabaseName();
        return DriverManager.getConnection(url, databaseConfig.getUsername(), databaseConfig.getPassword());
    }
}
