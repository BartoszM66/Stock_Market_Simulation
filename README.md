# High Availability Stock Market Simulation

A highly available, stateless REST API simulating a simplified stock exchange. Built with Spring Boot, PostgreSQL, Nginx, and Docker, designed to survive critical instance failures.

## Architecture & Key Engineering Decisions

To meet the non-functional requirements, especially the `/chaos` endpoint and high availability, the system is designed as a **Distributed and Stateless Architecture**:

1. **High Availability & Statelessness:**
   The application state (Bank, Wallets, Logs) is entirely offloaded to a shared PostgreSQL database. No in-memory storage is used for business data. This ensures that killing any Spring Boot instance via `/chaos` does not result in data loss.
2. **Load Balancing:**
   An **Nginx** reverse proxy acts as the entry point, distributing incoming traffic using the Round Robin algorithm to two identical Spring Boot instances (`app1` and `app2`). If one instance is killed, Nginx seamlessly routes traffic to the surviving node.
3. **Preventing Race Conditions:**
   With multiple instances running concurrently, there's a risk of simultaneous stock purchases leading to negative inventory. This is solved using **Optimistic Locking** (`@Version` in Hibernate/JPA). The database prevents concurrent modifications to the same record, ensuring robust transactional integrity.
4. **Integration Testing:**
   The logic is covered by integration tests using `MockMvc` and an in-memory `H2` database to ensure rapid, isolated test execution without requiring a running Docker daemon.

## How to Run (One-Command Setup)

The application is fully containerized and supports all major operating systems (Windows, Linux, macOS) and architectures (x64, arm64).

**Prerequisites:** Docker and Docker Compose installed.

### Windows
Open PowerShell or CMD in the project root directory and run:
```cmd
.\start.bat <PORT>
```
*Example: `.\start.bat 8080`*

### Linux / macOS
Open your terminal in the project root directory, grant execution rights (first time only), and run:
```bash
chmod +x start.sh
./start.sh <PORT>
```
*Example: `./start.sh 8080`*

*Note: The script will pull necessary images, compile the Java application using a multi-stage Docker build, and start the PostgreSQL database, two Spring Boot instances, and the Nginx load balancer.*

## Testing the `/chaos` (High Availability)

To verify the High Availability requirement:
1. Start the application on your preferred port (e.g., `8080`).
2. Send a POST request to kill one instance:
   `curl -X POST http://localhost:8080/chaos`
   *(You will likely receive a 502 Bad Gateway or empty response as the instance forcefully terminates `System.exit(1)`).*
3. Immediately send another request, e.g., check the bank state:
   `curl -X GET http://localhost:8080/stocks`
4. **Result:** The system will respond successfully (`200 OK`). Nginx automatically reroutes your request to the surviving instance.

## API Endpoints

### Bank Operations
* `GET /stocks` - Returns the current state of the bank.
* `POST /stocks` - Sets the state of the bank.
    * Body: `{"stocks": [{"name":"Apple", "quantity":10}, {"name":"Google", "quantity":5}]}`

### Wallet Operations
* `GET /wallets/{wallet_id}` - Returns the current state of a specific wallet.
* `GET /wallets/{wallet_id}/stocks/{stock_name}` - Returns the quantity of a specific stock in a wallet.
* `POST /wallets/{wallet_id}/stocks/{stock_name}` - Simulates buying or selling a stock.
    * Body: `{"type": "buy"}` OR `{"type": "sell"}`

### System Operations
* `GET /log` - Returns the audit log of all successful wallet operations, ordered chronologically.
* `POST /chaos` - Kills the instance serving the request.

## Technology Stack
* **Java 17**
* **Spring Boot 3.2** (Web, Data JPA, Validation)
* **PostgreSQL 15** (Shared State)
* **Nginx** (Load Balancer)
* **Docker & Docker Compose** (Containerization & Orchestration)
* **JUnit 5 & MockMvc** (Integration Testing)