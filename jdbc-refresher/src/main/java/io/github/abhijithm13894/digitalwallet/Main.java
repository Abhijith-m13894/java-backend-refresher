
package io.github.abhijithm13894.digitalwallet;

import io.github.abhijithm13894.digitalwallet.config.DatabaseConfig;
import io.github.abhijithm13894.digitalwallet.dao.CustomerDao;
import io.github.abhijithm13894.digitalwallet.dao.TransactionDao;
import io.github.abhijithm13894.digitalwallet.dao.WalletDao;
import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;
import io.github.abhijithm13894.digitalwallet.database.DatabaseCreator;
import io.github.abhijithm13894.digitalwallet.database.DatabaseInitializer;
import io.github.abhijithm13894.digitalwallet.model.Customer;
import io.github.abhijithm13894.digitalwallet.model.Wallet;
import io.github.abhijithm13894.digitalwallet.model.WalletTransaction;
import io.github.abhijithm13894.digitalwallet.service.CustomerService;
import io.github.abhijithm13894.digitalwallet.service.WalletService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        try {
            // 1. Load application configuration
            DatabaseConfig config = new DatabaseConfig();

            // 2. Create database if it does not exist
            DatabaseCreator creator = new DatabaseCreator(config);
            creator.createDatabaseIfMissing();

            // 3. Establish database connection
            DatabaseConnection databaseConnection =
                    new DatabaseConnection(config);

            // 4. Initialize database tables
            DatabaseInitializer initializer =
                    new DatabaseInitializer(databaseConnection);

            initializer.initializeTables();

            // 5. Initialize DAOs
            CustomerDao customerDao =
                    new CustomerDao(databaseConnection);

            WalletDao walletDao =
                    new WalletDao(databaseConnection);

            TransactionDao transactionDao =
                    new TransactionDao(databaseConnection);

            // 6. Initialize services
            CustomerService customerService =
                    new CustomerService(
                            databaseConnection,
                            customerDao,
                            walletDao
                    );

            WalletService walletService =
                    new WalletService(
                            databaseConnection,
                            walletDao,
                            transactionDao
                    );

            // 7. Create sample customers only if none exist
            List<Customer> customers = customerDao.findAll();

            if (customers.isEmpty()) {

                System.out.println("Creating sample customers...");

                customerService.createCustomerWithWallet(
                        new Customer(
                                "Abhijith",
                                "abhijith@gmail.com",
                                "9876543210"
                        )
                );

                customerService.createCustomerWithWallet(
                        new Customer(
                                "Aravind",
                                "aravind@gmail.com",
                                "9876543211"
                        )
                );

                customers = customerDao.findAll();
            }

            // 8. Ensure every customer has a wallet
            for (Customer customer : customers) {

                Wallet existingWallet =
                        walletDao.findByCustomerId(customer.getId());

                if (existingWallet == null) {

                    System.out.println(
                            "Creating missing wallet for customer: "
                                    + customer.getName()
                    );

                    try (Connection connection =
                                 databaseConnection.getConnection()) {

                        connection.setAutoCommit(false);

                        try {
                            walletDao.createWallet(
                                    connection,
                                    new Wallet(customer.getId())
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
            }

            // 9. Refresh customer list
            customers = customerDao.findAll();

            if (customers.size() < 2) {
                System.out.println(
                        "At least two customers are required for transfer."
                );
                return;
            }

            // 10. Find customer wallets
            Wallet senderWallet =
                    walletDao.findByCustomerId(customers.get(0).getId());

            Wallet receiverWallet =
                    walletDao.findByCustomerId(customers.get(1).getId());

            if (senderWallet == null || receiverWallet == null) {
                throw new SQLException(
                        "A customer wallet is missing."
                );
            }

            // 11. Execute demonstration deposit and transfer once
            List<WalletTransaction> existingHistory =
                    transactionDao.findByWalletId(senderWallet.getId());

            if (existingHistory.isEmpty()) {

                System.out.println("\nExecuting wallet demo...");

                // Deposit ₹1000
                walletService.addMoney(
                        senderWallet.getId(),
                        new BigDecimal("1000.00")
                );

                // Transfer ₹250
                walletService.transferMoney(
                        senderWallet.getId(),
                        receiverWallet.getId(),
                        new BigDecimal("250.00")
                );

            } else {
                System.out.println(
                        "\nExisting transactions found. "
                                + "Skipping demo deposit and transfer."
                );
            }

            // 12. Display wallet balances
            System.out.println("\n========== WALLET BALANCES ==========");

            senderWallet = walletService.getBalance(senderWallet.getId());
            receiverWallet = walletService.getBalance(receiverWallet.getId());

            System.out.println("Sender wallet: " + senderWallet);
            System.out.println("Receiver wallet: " + receiverWallet);

            // 13. Display transaction history
            System.out.println("\n========== TRANSACTION HISTORY ==========");

            List<WalletTransaction> history =
                    walletService.getTransactionHistory(
                            senderWallet.getId()
                    );

            if (history.isEmpty()) {
                System.out.println("No transactions found.");
            } else {
                for (WalletTransaction transaction : history) {
                    System.out.println(transaction);
                }
            }

            System.out.println("\nApplication completed successfully.");

        } catch (SQLException | RuntimeException e) {

            System.err.println("Application execution failed.");
            e.printStackTrace();
        }
    }
}
