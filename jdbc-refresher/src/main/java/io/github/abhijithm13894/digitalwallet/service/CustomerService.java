
package io.github.abhijithm13894.digitalwallet.service;

import io.github.abhijithm13894.digitalwallet.dao.CustomerDao;
import io.github.abhijithm13894.digitalwallet.dao.WalletDao;
import io.github.abhijithm13894.digitalwallet.database.DatabaseConnection;
import io.github.abhijithm13894.digitalwallet.model.Customer;
import io.github.abhijithm13894.digitalwallet.model.Wallet;

import java.sql.Connection;
import java.sql.SQLException;

public class CustomerService {

    private final DatabaseConnection databaseConnection;
    private final CustomerDao customerDao;
    private final WalletDao walletDao;

    public CustomerService(
            DatabaseConnection databaseConnection,
            CustomerDao customerDao,
            WalletDao walletDao) {

        this.databaseConnection = databaseConnection;
        this.customerDao = customerDao;
        this.walletDao = walletDao;
    }

    public Customer createCustomerWithWallet(Customer customer)
            throws SQLException {

        try (Connection connection = databaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                Customer savedCustomer =
                        customerDao.createCustomer(connection, customer);

                Wallet wallet = new Wallet(savedCustomer.getId());

                walletDao.createWallet(connection, wallet);

                connection.commit();

                return savedCustomer;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
