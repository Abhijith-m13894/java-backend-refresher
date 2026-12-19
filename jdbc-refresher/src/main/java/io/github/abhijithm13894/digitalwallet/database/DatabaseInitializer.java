
package io.github.abhijithm13894.digitalwallet.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    private final DatabaseConnection databaseConnection;

    public DatabaseInitializer(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public void initializeTables() throws SQLException {

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            // 1. Customers table
            String customersTable = """
                    CREATE TABLE IF NOT EXISTS customers (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        email VARCHAR(150) UNIQUE NOT NULL,
                        mobile_number VARCHAR(15) UNIQUE,
                        created_at BIGINT NOT NULL DEFAULT
                            ((EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000)::BIGINT),
                        updated_at BIGINT NOT NULL DEFAULT
                            ((EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000)::BIGINT)
                    )
                    """;

            statement.executeUpdate(customersTable);


            // 2. Wallets table
            String walletsTable = """
                    CREATE TABLE IF NOT EXISTS wallets (
                        id BIGSERIAL PRIMARY KEY,
                        customer_id BIGINT UNIQUE NOT NULL,
                        balance NUMERIC(19, 2) NOT NULL DEFAULT 0.00,
                        created_at BIGINT NOT NULL DEFAULT
                            ((EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000)::BIGINT),
                        updated_at BIGINT NOT NULL DEFAULT
                            ((EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000)::BIGINT),

                        CONSTRAINT fk_wallet_customer
                            FOREIGN KEY (customer_id)
                            REFERENCES customers(id),

                        CONSTRAINT chk_wallet_balance
                            CHECK (balance >= 0)
                    )
                    """;

            statement.executeUpdate(walletsTable);


            // 3. Wallet transactions table
            String transactionsTable = """
                    CREATE TABLE IF NOT EXISTS wallet_transactions (
                        id BIGSERIAL PRIMARY KEY,
                        transaction_type VARCHAR(20) NOT NULL DEFAULT 'TRANSFER',
                        from_wallet_id BIGINT,
                        to_wallet_id BIGINT NOT NULL,
                        amount NUMERIC(19, 2) NOT NULL,
                        status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
                        created_at BIGINT NOT NULL DEFAULT
                            ((EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000)::BIGINT),

                        CONSTRAINT fk_transaction_sender
                            FOREIGN KEY (from_wallet_id)
                            REFERENCES wallets(id),

                        CONSTRAINT fk_transaction_receiver
                            FOREIGN KEY (to_wallet_id)
                            REFERENCES wallets(id),

                        CONSTRAINT chk_transaction_amount
                            CHECK (amount > 0),

                        CONSTRAINT chk_transaction_status
                            CHECK (status IN ('SUCCESS', 'FAILED', 'PENDING')),

                        CONSTRAINT chk_transaction_type
                            CHECK (
                                (transaction_type = 'DEPOSIT'
                                    AND from_wallet_id IS NULL)
                                OR
                                (transaction_type = 'TRANSFER'
                                    AND from_wallet_id IS NOT NULL
                                    AND from_wallet_id <> to_wallet_id)
                            )
                    )
                    """;

            statement.executeUpdate(transactionsTable);


            // 4. Migrate existing transaction table
            // Add transaction_type if it does not already exist.
            statement.executeUpdate("""
                    ALTER TABLE wallet_transactions
                    ADD COLUMN IF NOT EXISTS transaction_type
                    VARCHAR(20) NOT NULL DEFAULT 'TRANSFER'
                    """);

            // Allow deposits without a sender wallet.
            statement.executeUpdate("""
                    ALTER TABLE wallet_transactions
                    ALTER COLUMN from_wallet_id DROP NOT NULL
                    """);


            // 5. Add transaction type constraint if missing
            statement.execute("""
                    DO $$
                    BEGIN
                        IF NOT EXISTS (
                            SELECT 1
                            FROM pg_constraint
                            WHERE conname = 'chk_transaction_type'
                              AND conrelid =
                                  'wallet_transactions'::regclass
                        ) THEN

                            ALTER TABLE wallet_transactions
                            ADD CONSTRAINT chk_transaction_type
                            CHECK (
                                (transaction_type = 'DEPOSIT'
                                    AND from_wallet_id IS NULL)
                                OR
                                (transaction_type = 'TRANSFER'
                                    AND from_wallet_id IS NOT NULL
                                    AND from_wallet_id <> to_wallet_id)
                            );

                        END IF;
                    END
                    $$
                    """);


            System.out.println("Customers table initialized.");
            System.out.println("Wallets table initialized.");
            System.out.println("Wallet transactions table initialized.");
            System.out.println("Database schema verified and updated.");
        }
    }
}
