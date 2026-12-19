
package io.github.abhijithm13894.digitalwallet;

import io.github.abhijithm13894.digitalwallet.config.DatabaseConfig;
import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;
import io.github.abhijithm13894.digitalwallet.database.DatabaseCreator;


import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try {
            // 1. Load application configuration
            DatabaseConfig databaseConfig = new DatabaseConfig();
            // 2. Create database if it does not exist
            DatabaseCreator databaseCreator =
                    new DatabaseCreator(databaseConfig);

            databaseCreator.createDatabaseIfMissing();

            // 3. Establish connection to application database
            DatabaseConnection databaseConnection =
                    new DatabaseConnection(databaseConfig);

            try (Connection connection = databaseConnection.getConnection()) {

                System.out.println("Database connection successful!");
                System.out.println(
                        "Connected to: " + connection.getCatalog()
                );
            }

        } catch (SQLException e) {
            System.out.println("Database initialization failed!");
            e.printStackTrace();
        }
    }
}
