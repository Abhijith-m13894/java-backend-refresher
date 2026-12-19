
package io.github.abhijithm13894.digitalwallet.service;

import io.github.abhijithm13894.digitalwallet.dao.TransactionDao;
import io.github.abhijithm13894.digitalwallet.dao.WalletDao;
import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;
import io.github.abhijithm13894.digitalwallet.model.Wallet;
import io.github.abhijithm13894.digitalwallet.model.WalletTransaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class WalletService {

    private final DatabaseConnection databaseConnection;
    private final WalletDao walletDao;
    private final TransactionDao transactionDao;

    public WalletService(
            DatabaseConnection databaseConnection,
            WalletDao walletDao,
            TransactionDao transactionDao) {

        this.databaseConnection = databaseConnection;
        this.walletDao = walletDao;
        this.transactionDao = transactionDao;
    }

    public Wallet getBalance(long walletId) throws SQLException {
        Wallet wallet = walletDao.findById(walletId);

        if (wallet == null) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }

        return wallet;
    }

    public void addMoney(long walletId, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        try (Connection connection = databaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                Wallet wallet =
                        walletDao.findByIdForUpdate(connection, walletId);

                if (wallet == null) {
                    throw new IllegalArgumentException(
                            "Wallet not found: " + walletId
                    );
                }

                BigDecimal newBalance = wallet.getBalance().add(amount);

                walletDao.updateBalance(
                        connection, walletId, newBalance
                );

                transactionDao.createTransaction(
                        connection,
                        "DEPOSIT",
                        null,
                        walletId,
                        amount
                );

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void transferMoney(
            long fromWalletId,
            long toWalletId,
            BigDecimal amount
    ) throws SQLException {

        validateAmount(amount);

        if (fromWalletId == toWalletId) {
            throw new IllegalArgumentException(
                    "Cannot transfer money to the same wallet."
            );
        }

        try (Connection connection = databaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // Always lock in ascending ID order to reduce deadlocks.
                long firstId = Math.min(fromWalletId, toWalletId);
                long secondId = Math.max(fromWalletId, toWalletId);

                Wallet firstWallet =
                        walletDao.findByIdForUpdate(connection, firstId);

                Wallet secondWallet =
                        walletDao.findByIdForUpdate(connection, secondId);

                if (firstWallet == null || secondWallet == null) {
                    throw new IllegalArgumentException(
                            "Sender or receiver wallet does not exist."
                    );
                }

                Wallet sender = fromWalletId == firstId
                        ? firstWallet : secondWallet;

                Wallet receiver = toWalletId == firstId
                        ? firstWallet : secondWallet;

                if (sender.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient wallet balance."
                    );
                }

                BigDecimal senderBalance =
                        sender.getBalance().subtract(amount);

                BigDecimal receiverBalance =
                        receiver.getBalance().add(amount);

                walletDao.updateBalance(
                        connection, sender.getId(), senderBalance
                );

                walletDao.updateBalance(
                        connection, receiver.getId(), receiverBalance
                );

                transactionDao.createTransaction(
                        connection,
                        "TRANSFER",
                        fromWalletId,
                        toWalletId,
                        amount
                );

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<WalletTransaction> getTransactionHistory(long walletId)
            throws SQLException {

        Wallet wallet = walletDao.findById(walletId);

        if (wallet == null) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }

        return transactionDao.findByWalletId(walletId);
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero."
            );
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places."
            );
        }
    }
}
