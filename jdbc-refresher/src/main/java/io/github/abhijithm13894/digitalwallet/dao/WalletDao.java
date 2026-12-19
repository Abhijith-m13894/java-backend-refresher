
package io.github.abhijithm13894.digitalwallet.dao;

import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;
import io.github.abhijithm13894.digitalwallet.model.Wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WalletDao {

    private final DatabaseConnection databaseConnection;

    public WalletDao(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public Wallet createWallet(
            Connection connection, Wallet wallet
    ) throws SQLException {

        String sql = """
                INSERT INTO wallets (customer_id, balance)
                VALUES (?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, wallet.getCustomerId());
            statement.setBigDecimal(2, wallet.getBalance());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Wallet creation failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    wallet.setId(keys.getLong("id"));
                    return wallet;
                }
                throw new SQLException("Wallet ID was not generated.");
            }
        }
    }

    public Wallet findById(long walletId) throws SQLException {

        String sql = """
                SELECT id, customer_id, balance, created_at, updated_at
                FROM wallets
                WHERE id = ?
                """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, walletId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapWallet(resultSet);
                }
                return null;
            }
        }
    }

    public Wallet findByCustomerId(long customerId) throws SQLException {

        String sql = """
                SELECT id, customer_id, balance, created_at, updated_at
                FROM wallets
                WHERE customer_id = ?
                """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapWallet(resultSet);
                }
                return null;
            }
        }
    }

    public Wallet findByIdForUpdate(
            Connection connection, long walletId
    ) throws SQLException {

        String sql = """
                SELECT id, customer_id, balance, created_at, updated_at
                FROM wallets
                WHERE id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, walletId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapWallet(resultSet);
                }
                return null;
            }
        }
    }

    public void updateBalance(
            Connection connection,
            long walletId,
            BigDecimal newBalance
    ) throws SQLException {

        String sql = """
                UPDATE wallets
                SET balance = ?,
                    updated_at = (
                        (EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000)::BIGINT
                    )
                WHERE id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, newBalance);
            statement.setLong(2, walletId);

            if (statement.executeUpdate() != 1) {
                throw new SQLException("Wallet balance update failed.");
            }
        }
    }

    private Wallet mapWallet(ResultSet resultSet) throws SQLException {

        return new Wallet(
                resultSet.getLong("id"),
                resultSet.getLong("customer_id"),
                resultSet.getBigDecimal("balance"),
                resultSet.getLong("created_at"),
                resultSet.getLong("updated_at")
        );
    }
}
