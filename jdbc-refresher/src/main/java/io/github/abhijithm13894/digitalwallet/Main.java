package io.github.abhijithm13894.digitalwallet;

import io.github.abhijithm13894.digitalwallet.config.DatabaseConfig;
import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        DatabaseConfig databaseConfig = new DatabaseConfig();

        DatabaseConnection databaseConnection =
                new DatabaseConnection(databaseConfig);

        try (Connection connection = databaseConnection.getConnection()) {
            System.out.println("Database connection successful!");
            System.out.println("Connected to: " +
                    connection.getCatalog());

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
