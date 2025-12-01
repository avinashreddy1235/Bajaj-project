# Bajaj Finserv Health - Qualifier 1 Solution

This is a Spring Boot application built for the Bajaj Finserv Health Qualifier 1 assessment.

## Problem Statement
Build a Spring Boot app that:
1.  On startup, sends a POST request to generate a webhook.
2.  Solves a SQL problem: "Find the highest salaried employee, per department, but do not include payments that were made on the 1st day of the month."
3.  Sends the solution (SQL query) to the returned webhook URL using a JWT token.

## Technology Stack
-   **Language**: Java 17
-   **Framework**: Spring Boot 3.2.3
-   **Build Tool**: Maven

## How to Run

### Prerequisites
-   Java 17 or higher
-   Maven

### Steps
1.  Clone the repository.
2.  Build the project:
    ```bash
    mvn clean package
    ```
3.  Run the JAR file:
    ```bash
    java -jar target/bajaj-finserv-health-0.0.1-SNAPSHOT.jar
    ```
    *Alternatively, run directly using Maven:*
    ```bash
    mvn spring-boot:run
    ```

## Logic Implementation
The core logic is implemented in `src/main/java/com/example/bajaj_finserv_health/runner/AssignmentRunner.java`.

### SQL Query Logic
The application constructs a SQL query that:
1.  Filters out payments made on the 1st of the month (`DAY(PAYMENT_TIME) != 1`).
2.  Sums the valid payment amounts per employee.
3.  Ranks employees within each department based on total salary.
4.  Selects the top-ranked employee (Rank 1) for each department.

**Output Columns**: `DEPARTMENT_NAME`, `SALARY`, `EMPLOYEE_NAME`, `AGE`.

## Submission Details
-   **GitHub Repo**: https://github.com/avinashreddy1235/Bajaj-project
-   **JAR File**: Located in `target/` directory after build.
