
package io.github.abhijithm13894.digitalwallet.database;

import io.github.abhijithm13894.digitalwallet.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseCreator {

    private final DatabaseConfig databaseConfig;

    public DatabaseCreator(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public void createDatabaseIfMissing() throws SQLException {

        // Connect to PostgreSQL's default maintenance database.
        String adminUrl = "jdbc:postgresql://"
                + databaseConfig.getHost()
                + ":"
                + databaseConfig.getPort()
                + "/postgres";

        try (Connection connection = DriverManager.getConnection(
                adminUrl,
                databaseConfig.getUsername(),
                databaseConfig.getPassword())) {

            // Check whether our application database already exists.
            String checkDatabaseSql =
                    "SELECT 1 FROM pg_database WHERE datname = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(checkDatabaseSql)) {

                statement.setString(1, databaseConfig.getDatabaseName());

                try (ResultSet resultSet = statement.executeQuery()) {

                    if (resultSet.next()) {

                        System.out.println("Admin URL: " + adminUrl);
                        System.out.println("Configured database: " + databaseConfig.getDatabaseName());
                        System.out.println(
                                "Database already exists: "
                                        + databaseConfig.getDatabaseName()
                        );
                        return;
                    }
                }
            }

            // Database identifiers cannot be supplied as SQL parameters.
            // Quote the configured name safely before using it in CREATE DATABASE.
            String databaseName = "\""
                    + databaseConfig.getDatabaseName().replace("\"", "\"\"")
                    + "\"";

            String createDatabaseSql = "CREATE DATABASE " + databaseName;

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(createDatabaseSql);

                System.out.println(
                        "Database created successfully: "
                                + databaseConfig.getDatabaseName()
                );
            }
        }
    }
}
