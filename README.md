# Banking System Simulator (Spring Boot Monolith)

This project is the Phase 1 implementation of a Banking System, transforming a Core Java console application into a robust, enterprise-level Spring Boot monolithic backend.

It exposes a full set of RESTful APIs to manage bank accounts and perform financial transactions, with all data persisted in a MongoDB database.

---

## Architecture

[cite_start]This application follows a clean, layered architecture as required by the project specifications[cite: 119]:



[Image of Spring Boot layered architecture diagram]


* **Controller Layer (`controller`):** Handles all incoming HTTP requests, validates input, and routes them to the service layer.
* **Service Layer (`service`):** Contains all the core business logic (e.g., "how to make a deposit," "how to check for sufficient funds")[cite: 205].
* **Repository Layer (`repository`):** Manages all database communication using Spring Data MongoDB interfaces[cite: 205].
* **Model Layer (`model`):** Defines the data structures (`Account`, `Transaction`) that are stored in MongoDB[cite: 205, 198].
* **Exception Layer (`exception`):** Provides custom exceptions and a global handler to return standardized error messages to the user[cite: 193].

---

## Technologies Used

* **Framework:** Spring Boot [cite: 212]
* **Database:** MongoDB (using Spring Data MongoDB) [cite: 215]
* **Build Tool:** Maven [cite: 215]
* **Testing:** JUnit 5 & Mockito [cite: 215]
* **API Testing:** Postman [cite: 215]
* **Validation:** Jakarta Bean Validation [cite: 215]

---

## API Endpoints

All endpoints are available under the base URL: `http://localhost:8080/api/accounts`

| Operation | HTTP Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Create Account** | `POST` | `/api/accounts` | Creates a new bank account. |
| **Get Account** | `GET` | `/api/accounts/{accountNumber}` | Retrieves details for a single account. |
| **Deposit Funds** | `PUT` | `/api/accounts/{accountNumber}/deposit` | Adds funds to an account's balance. |
| **Withdraw Funds** | `PUT` | `/api/accounts/{accountNumber}/withdraw` | Withdraws funds from an account's balance. |
| **Transfer Funds** | `POST` | `/api/accounts/transfer` | Moves funds between two accounts. |
| **Get Transactions** | `GET` | `/api/accounts/{accountNumber}/transactions` | Fetches a list of all transactions for an account. |

---

## How to Run Locally

1.  **Prerequisites:**
    * Java 17 or newer
    * Maven 3.x+
    * MongoDB running locally (e.g., on `mongodb://localhost:27017`)

2.  **Clone the Repository:**
    ```bash
    git clone [https://github.com/your-username/your-repo-name.git](https://github.com/your-username/your-repo-name.git)
    cd your-repo-name
    ```

3.  **Configure Database:**
    * Open `src/main/resources/application.properties`.
    * Make sure the `spring.data.mongodb.uri` matches your local MongoDB instance (e.g., `spring.data.mongodb.uri=mongodb://localhost:27017/banking_db_monolith`).

4.  **Run the Application:**
    * You can run the `BankingSystemMonolithApplication.java` file directly from your IDE (IntelliJ).
    * Alternatively, you can run from the terminal:
        ```bash
        mvn spring-boot:run
        ```
    * The server will start on `http://localhost:8080`.

## How to Test with Postman

### 1. Create Account
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/accounts`
* **Body (raw, JSON):**
    ```json
    {
        "holderName": "Your Name"
    }
    ```
* **Response:** `201 Created`. (Copy the `accountNumber` from the response).

### 2. Deposit
* **Method:** `PUT`
* **URL:** `http://localhost:8080/api/accounts/{your-account-number}/deposit`
* **Body (raw, JSON):**
    ```json
    {
        "amount": 1000.0
    }
    ```

### 3. Transfer
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/accounts/transfer`
* **Body (raw, JSON):**
    ```json
    {
        "fromAccount": "ACCOUNT_A_NUMBER",
        "toAccount": "ACCOUNT_B_NUMBER",
        "amount": 250.0
    }
    ```