
package io.github.abhijithm13894.digitalwallet.dao;

import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;
import io.github.abhijithm13894.digitalwallet.model.WalletTransaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {

    private final DatabaseConnection databaseConnection;

    public TransactionDao(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public WalletTransaction createTransaction(
            Connection connection,
            String type,
            Long fromWalletId,
            long toWalletId,
            BigDecimal amount
    ) throws SQLException {

        String sql = """
                INSERT INTO wallet_transactions
                    (transaction_type, from_wallet_id, to_wallet_id, amount)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, type);

            if (fromWalletId == null) {
                statement.setNull(2, java.sql.Types.BIGINT);
            } else {
                statement.setLong(2, fromWalletId);
            }

            statement.setLong(3, toWalletId);
            statement.setBigDecimal(4, amount);

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Transaction recording failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new WalletTransaction(
                            keys.getLong("id"),
                            type,
                            fromWalletId,
                            toWalletId,
                            amount,
                            "SUCCESS",
                            System.currentTimeMillis()
                    );
                }
                throw new SQLException("Transaction ID was not generated.");
            }
        }
    }

    public List<WalletTransaction> findByWalletId(long walletId)
            throws SQLException {

        String sql = """
                SELECT id, transaction_type, from_wallet_id,
                       to_wallet_id, amount, status, created_at
                FROM wallet_transactions
                WHERE from_wallet_id = ? OR to_wallet_id = ?
                ORDER BY id DESC
                """;

        List<WalletTransaction> transactions = new ArrayList<>();

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, walletId);
            statement.setLong(2, walletId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    long sender = resultSet.getLong("from_wallet_id");
                    Long fromWalletId = resultSet.wasNull() ? null : sender;

                    transactions.add(new WalletTransaction(
                            resultSet.getLong("id"),
                            resultSet.getString("transaction_type"),
                            fromWalletId,
                            resultSet.getLong("to_wallet_id"),
                            resultSet.getBigDecimal("amount"),
                            resultSet.getString("status"),
                            resultSet.getLong("created_at")
                    ));
                }
            }
        }

        return transactions;
    }
}
