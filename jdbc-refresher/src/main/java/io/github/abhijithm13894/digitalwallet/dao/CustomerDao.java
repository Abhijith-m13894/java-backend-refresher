
package io.github.abhijithm13894.digitalwallet.dao;

import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;
import io.github.abhijithm13894.digitalwallet.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {

    private final DatabaseConnection databaseConnection;

    public CustomerDao(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public Customer createCustomer(
            Connection connection, Customer customer
    ) throws SQLException {

        String sql = """
                INSERT INTO customers (name, email, mobile_number)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getMobileNumber());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Customer creation failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setId(keys.getLong("id"));
                    return customer;
                }
                throw new SQLException("Customer ID was not generated.");
            }
        }
    }

    public Customer findById(long customerId) throws SQLException {

        String sql = """
                SELECT id, name, email, mobile_number
                FROM customers
                WHERE id = ?
                """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapCustomer(resultSet);
                }
                return null;
            }
        }
    }

    public List<Customer> findAll() throws SQLException {

        String sql = """
                SELECT id, name, email, mobile_number
                FROM customers
                ORDER BY id
                """;

        List<Customer> customers = new ArrayList<>();

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                customers.add(mapCustomer(resultSet));
            }
        }

        return customers;
    }

    public Customer updateCustomer(Customer customer) throws SQLException {

        String sql = """
                UPDATE customers
                SET name = ?,
                    email = ?,
                    mobile_number = ?,
                    updated_at = (
                        (EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000)::BIGINT
                    )
                WHERE id = ?
                """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getMobileNumber());
            statement.setLong(4, customer.getId());

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                        "Customer not found: " + customer.getId()
                );
            }

            return customer;
        }
    }

    private Customer mapCustomer(ResultSet resultSet) throws SQLException {

        return new Customer(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("mobile_number")
        );
    }
}
