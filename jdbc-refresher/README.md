# Digital Wallet – JDBC Refresher

A Java-based Digital Wallet application built using **Core Java, JDBC and PostgreSQL**. This project demonstrates fundamental Java backend development concepts, database interaction, DAO and Service layer architecture, and transaction management.

The application supports customer registration, automatic wallet creation, money deposits, wallet-to-wallet transfers and transaction history.

## Features

### Customer Management
- Register new customers.
- Automatically create a wallet with a zero balance during customer registration.
- Find customers by ID.
- Retrieve all customers.
- Update customer information.

### Wallet Management
- Create wallets associated with customers.
- Retrieve wallet details.
- Check wallet balances.
- Maintain monetary balances using `BigDecimal`.

### Wallet Operations
- Add money to a wallet.
- Transfer money between wallets.
- Validate transaction amounts.
- Prevent transfers to the same wallet.
- Prevent transfers exceeding the available balance.
- Retrieve wallet transaction history.

### Transaction Management
- Atomic database transactions using JDBC.
- Commit and rollback handling.
- Row-level locking using PostgreSQL `SELECT ... FOR UPDATE`.
- Record deposits and transfers.
- Maintain transaction timestamps using Unix epoch milliseconds.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| JDBC | Database connectivity |
| PostgreSQL | Relational database |
| Maven | Dependency management and build |
| IntelliJ IDEA | Development environment |

## Project Architecture

The application follows a layered architecture with separate responsibilities for database access and business logic.

```text
digitalwallet/
│
├── Main.java
│
├── config/
│   └── DatabaseConfig.java
│
├── database/
│   ├── DatabaseConnection.java
│   ├── DatabaseCreator.java
│   └── DatabaseInitializer.java
│
├── model/
│   ├── Customer.java
│   ├── Wallet.java
│   └── WalletTransaction.java
│
├── dao/
│   ├── CustomerDao.java
│   ├── WalletDao.java
│   └── TransactionDao.java
│
└── service/
    ├── CustomerService.java
    └── WalletService.java
```

### Layer Responsibilities

**Config**
- Loads database configuration from application properties.

**Database**
- Establishes PostgreSQL connections.
- Creates the application database if it does not exist.
- Initializes and updates the database schema.

**Model**
- Represents application entities such as Customer, Wallet and WalletTransaction.

**DAO (Data Access Object)**
- Encapsulates SQL queries and database operations.
- Separates persistence logic from business logic.

**Service**
- Coordinates business operations.
- Handles transaction boundaries and business validations.
- Ensures customer registration and wallet creation happen atomically.

## Database Design

The application uses three primary tables.

### 1. customers

Stores customer information.

| Column | Description |
|---|---|
| id | Primary key |
| name | Customer name |
| email | Unique email address |
| mobile_number | Unique mobile number |
| created_at | Creation timestamp |
| updated_at | Last update timestamp |

### 2. wallets

Stores wallet information and balances.

| Column | Description |
|---|---|
| id | Primary key |
| customer_id | Foreign key referencing customers |
| balance | Wallet balance |
| created_at | Creation timestamp |
| updated_at | Last update timestamp |

Each customer can have only one wallet.

### 3. wallet_transactions

Stores deposit and transfer records.

| Column | Description |
|---|---|
| id | Primary key |
| transaction_type | DEPOSIT or TRANSFER |
| from_wallet_id | Sender wallet (NULL for deposits) |
| to_wallet_id | Receiver wallet |
| amount | Transaction amount |
| status | Transaction status |
| created_at | Transaction timestamp |

## Important Implementation Concepts

### 1. JDBC and PreparedStatement

SQL queries are executed using `PreparedStatement` with parameterized inputs to avoid constructing queries through string concatenation.

### 2. Generated Keys

Generated database IDs are retrieved using `Statement.RETURN_GENERATED_KEYS`.

### 3. Resource Management

Try-with-resources is used to automatically close database connections, statements and result sets.

### 4. Database Transactions

Customer registration and wallet creation are performed within a single transaction.

If either operation fails, the transaction is rolled back.

Wallet deposits and transfers also use database transactions to maintain consistency.

### 5. Concurrency Control

Wallet records are locked using PostgreSQL's `SELECT ... FOR UPDATE` during balance-changing operations.

Transfer operations acquire wallet locks in a consistent ID order to reduce deadlock risk.

### 6. Monetary Precision

`BigDecimal` is used for monetary calculations instead of floating-point types.

### 7. Timestamp Management

Timestamps are stored as Unix epoch milliseconds, representing UTC-based instants.

## Setup and Execution

### Prerequisites

- JDK 21 or later.
- PostgreSQL.
- Maven.
- IntelliJ IDEA or another Java IDE.

### 1. Clone the repository

```bash
git clone https://github.com/Abhijith-m13894/java-backend-refresher.git
```

Navigate to the project:

```bash
cd java-backend-refresher/jdbc-refresher
```

### 2. Configure PostgreSQL

Create an `application.properties` file under:

```text
src/main/resources/
```

Add the following configuration:

```properties
db.host=localhost
db.port=5432
db.name=digital_wallet
db.username=postgres
db.password=YOUR_PASSWORD
```

Replace `YOUR_PASSWORD` with your PostgreSQL password.

**Important:** Do not commit the actual `application.properties` file containing database credentials. Use `application.properties.example` as the tracked configuration template.

### 3. Build the project

```bash
mvn clean compile
```

### 4. Run the application

Run the `Main.java` class from IntelliJ IDEA.

The application initializes the database schema, creates sample customers and wallets when necessary, and demonstrates a deposit and transfer.

## Sample Demonstration

For a fresh database, the demonstration performs the following operations:

1. Registers Abhijith and Aravind.
2. Creates a zero-balance wallet for each customer.
3. Deposits ₹1,000 into Abhijith's wallet.
4. Transfers ₹250 from Abhijith to Aravind.
5. Displays both wallet balances.
6. Displays the transaction history.

Expected balances:

| Customer | Wallet Balance |
|---|---:|
| Abhijith | ₹750.00 |
| Aravind | ₹250.00 |

Total wallet balance remains ₹1,000.00.

The demonstration skips the deposit and transfer if the sender wallet already has transaction history.

## Learning Objectives

This project was developed to practise:

- Java database connectivity.
- SQL and relational database design.
- DAO and Service layer separation.
- Object-relational data mapping through manual JDBC operations.
- Transaction management.
- Database consistency and concurrency control.
- Exception handling and resource management.
- Backend application structuring.

## Future Enhancements

- REST API implementation using Spring Boot.
- Hibernate and Spring Data JPA integration.
- Customer authentication and authorization.
- Wallet account lifecycle management.
- Idempotency support for financial operations.
- Improved transaction audit and failure tracking.
- Unit and integration testing.
- Logging and centralized exception handling.

---

**Project:** Java Backend Refresher  
**Module:** JDBC Digital Wallet  
**Language:** Java 21  
**Database:** PostgreSQL
