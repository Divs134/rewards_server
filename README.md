# Retailer Rewards Program

A Spring Boot REST API that calculates reward points for customers based on their purchase transactions over a three-month period.

## Reward Rules

- **2 points** for every dollar spent over $100
- **1 point** for every dollar spent between $50 and $100
- **0 points** for purchases under $50

Example: A $120 purchase earns `2 × 20 + 1 × 50 = 90 points`

## Tech Stack

- Java 17, Spring Boot 3.1.5
- Spring Data JPA, H2 Database
- SQL scripts for schema and data initialization
- JUnit 5, Mockito, AssertJ for testing
- Lombok for reducing boilerplate

## Project Structure

```
rewards-program/
├── src/main/java/com/retailer/rewards/
│   ├── RewardsApplication.java
│   ├── controller/
│   │   └── RewardsController.java
│   ├── dto/
│   │   ├── AllCustomersRewardsDTO.java
│   │   └── MonthlyRewardsDTO.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   └── InvalidParameterException.java
│   ├── model/
│   │   └── Transaction.java
│   ├── repository/
│   │   └── TransactionRepository.java
│   ├── service/
│   │   ├── RewardsService.java
│   │   └── RewardsServiceImpl.java
│   └── util/
│       └── RewardsCalculator.java
├── src/main/resources/
│   ├── application.properties
│   ├── schema.sql
│   └── data.sql
├── src/test/java/com/retailer/rewards/
│   ├── RewardsIntegrationTest.java
│   ├── controller/
│   │   └── RewardsControllerTest.java
│   └── service/
│       └── RewardsServiceTest.java
├── pom.xml
└── README.md
```

## SQL Scripts

The application uses SQL scripts (not Hibernate auto-DDL) to set up the database on startup.

- **`schema.sql`** — Creates the `transactions` table with columns: `transaction_id`, `customer_id`, `customer_name`, `amount`, and `transaction_date`.
- **`data.sql`** — Populates sample transactions for 5 customers spanning January–June 2024. Customer info (ID and name) is stored directly on each transaction row.

These scripts are executed automatically by Spring Boot on every startup (configured via `spring.sql.init.mode=always` in `application.properties`). Since H2 is an in-memory database, the schema and data are recreated fresh each time the app starts.

To modify the sample dataset, edit `src/main/resources/data.sql` and restart the application.

## How to Run

### Prerequisites

- JDK 17+
- Maven 3.6+

### Steps

1. Build the project:

```bash
mvn clean package
```

2. Run the application:

```bash
java -jar target/rewards-program-1.0.0.jar
```

3. The app starts at **http://localhost:8080**. Verify with:

```bash
curl http://localhost:8080/api/rewards/all-rewards
```

### Run Tests

```bash
mvn test
```

## API Endpoints

The API calculates rewards based on the **current system date**. It automatically considers the three-month window ending at the current month.

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/rewards/all-rewards` | Three-month rewards for all customers with monthly breakdown, totals, and grand total |
| GET | `/api/rewards/customer/{customerId}` | Three-month rewards for a specific customer with monthly breakdown and total |

## Sample API Requests and Responses

### 1. Get all customers' rewards (valid request)

**Request:**

```bash
curl http://localhost:8080/api/rewards/all-rewards
```

**Response (200 OK):**

```json
{
  "customers": [
    {
      "customerId": 1,
      "customerName": "John Smith",
      "monthlyRewards": [
        { "year": 2024, "month": 1, "rewardPoints": 270 },
        { "year": 2024, "month": 2, "rewardPoints": 140 },
        { "year": 2024, "month": 3, "rewardPoints": 90 }
      ],
      "totalRewardPoints": 500
    },
    {
      "customerId": 2,
      "customerName": "Sarah Johnson",
      "monthlyRewards": [
        { "year": 2024, "month": 1, "rewardPoints": 60 },
        { "year": 2024, "month": 2, "rewardPoints": 350 },
        { "year": 2024, "month": 3, "rewardPoints": 0 }
      ],
      "totalRewardPoints": 410
    }
  ],
  "grandTotalRewardPoints": 910
}
```

### 2. Get a specific customer's rewards (valid request)

**Request:**

```bash
curl http://localhost:8080/api/rewards/customer/1
```

**Response (200 OK):**

```json
{
  "customerId": 1,
  "customerName": "John Smith",
  "monthlyRewards": [
    { "year": 2024, "month": 1, "rewardPoints": 270 },
    { "year": 2024, "month": 2, "rewardPoints": 140 },
    { "year": 2024, "month": 3, "rewardPoints": 90 }
  ],
  "totalRewardPoints": 500
}
```

### 3. Get rewards for a non-existent customer (invalid request)

**Request:**

```bash
curl http://localhost:8080/api/rewards/customer/999
```

**Response (400 Bad Request):**

```
Error: Customer not found: 999
```

## Sample Data

The application loads sample transactions for 5 customers via `data.sql`:

- **Customers 1–3** (John Smith, Sarah Johnson, Michael Chen) — transactions from January to June 2024 (6 months)
- **Customers 4–5** (Emily Rodriguez, David Williams) — transactions from January to March 2024 (3 months)

## H2 Console

Available at **http://localhost:8080/h2-console** during development.

- JDBC URL: `jdbc:h2:mem:rewardsdb`
- Username: `sa`
- Password: *(empty)*
