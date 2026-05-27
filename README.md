# PayFlow API

PayFlow is a clean Spring Boot backend for a simplified UPI-style payment app. It exposes REST APIs to register users, list users, search users by ID or UPI ID, and record money transfers between two UPI IDs.

## Tech Stack

- Java 17
- Spring Boot 3
- Maven
- Spring Web
- Spring Data JPA
- H2 Database

## Project Folder Structure

```text
payflow-api
├── pom.xml
├── README.md
├── PayFlow_Writeup.docx
├── PayFlow_Writeup.md
├── screenshots
└── src
    └── main
        ├── java
        │   └── com
        │       └── payflow
        │           ├── PayFlowApplication.java
        │           ├── controller
        │           │   ├── TransactionController.java
        │           │   └── UserController.java
        │           ├── entity
        │           │   ├── Transaction.java
        │           │   └── User.java
        │           ├── repository
        │           │   ├── TransactionRepository.java
        │           │   └── UserRepository.java
        │           └── service
        │               ├── TransactionService.java
        │               └── UserService.java
        └── resources
            └── application.properties
```

## Architecture Explanation

PayFlow follows a layered backend architecture: Controller -> Service -> Repository -> Database. The controller layer receives HTTP requests and returns HTTP responses. The service layer contains business logic, such as registering users and saving transactions. The repository layer talks to the database through Spring Data JPA, so the application does not need handwritten SQL for basic CRUD operations.

## How to Run the Project

```bash
mvn spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

H2 console:

```text
http://localhost:8080/h2-console
```

Use these H2 settings:

```text
JDBC URL: jdbc:h2:mem:payflowdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;NON_KEYWORDS=USER,TRANSACTION
Username: payflow
Password: 1234
```

## API Documentation

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/users` | Register a new user |
| GET | `/users` | Return all users |
| GET | `/users/{id}` | Return one user by user ID |
| GET | `/users/upi/{upiId}` | Return one user by UPI ID |
| GET | `/users/balance-above/{amount}` | Return users whose balance is above the amount using JPQL |
| POST | `/users/without-request-body-demo` | Demonstrate what happens when JSON is sent without `@RequestBody` |
| POST | `/transactions` | Record a money transfer |

## curl Commands and Example Responses

### 1. Register first user

```bash
curl -i -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Priya Sharma",
    "upiId": "priya@okaxis",
    "balance": 5000.0,
    "phoneNumber": "9876543210"
  }'
```

Example response:

```json
{
  "userId": 1,
  "name": "Priya Sharma",
  "upiId": "priya@okaxis",
  "balance": 5000.0,
  "phoneNumber": "9876543210"
}
```

### 2. Register second user

```bash
curl -i -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Rahul Verma",
    "upiId": "rahul@ybl",
    "balance": 3000.0,
    "phoneNumber": "9876501234"
  }'
```

Example response:

```json
{
  "userId": 2,
  "name": "Rahul Verma",
  "upiId": "rahul@ybl",
  "balance": 3000.0,
  "phoneNumber": "9876501234"
}
```

### 3. Get all users

```bash
curl -i http://localhost:8080/users
```

Example response:

```json
[
  {
    "userId": 1,
    "name": "Priya Sharma",
    "upiId": "priya@okaxis",
    "balance": 5000.0,
    "phoneNumber": "9876543210"
  },
  {
    "userId": 2,
    "name": "Rahul Verma",
    "upiId": "rahul@ybl",
    "balance": 3000.0,
    "phoneNumber": "9876501234"
  }
]
```

### 4. Get user by ID

```bash
curl -i http://localhost:8080/users/1
```

Example response:

```json
{
  "userId": 1,
  "name": "Priya Sharma",
  "upiId": "priya@okaxis",
  "balance": 5000.0,
  "phoneNumber": "9876543210"
}
```

### 5. Get user by UPI ID

```bash
curl -i http://localhost:8080/users/upi/priya@okaxis
```

Example response:

```json
{
  "userId": 1,
  "name": "Priya Sharma",
  "upiId": "priya@okaxis",
  "balance": 5000.0,
  "phoneNumber": "9876543210"
}
```

### 6. Send money

```bash
curl -i -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "senderUpiId": "priya@okaxis",
    "receiverUpiId": "rahul@ybl",
    "amount": 750.0,
    "note": "Dinner split"
  }'
```

Example response:

```json
{
  "transactionId": 1,
  "senderUpiId": "priya@okaxis",
  "receiverUpiId": "rahul@ybl",
  "amount": 750.0,
  "note": "Dinner split"
}
```

### 7. Find users with balance above an amount

```bash
curl -i http://localhost:8080/users/balance-above/4000
```

Example response:

```json
[
  {
    "userId": 1,
    "name": "Priya Sharma",
    "upiId": "priya@okaxis",
    "balance": 5000.0,
    "phoneNumber": "9876543210"
  }
]
```

### 8. Demonstrate `@RequestBody`

Normal API call using `@RequestBody`:

```bash
curl -i -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ananya Iyer",
    "upiId": "ananya@oksbi",
    "balance": 2500.0,
    "phoneNumber": "9123456780"
  }'
```

Expected controller console output:

```text
User received with @RequestBody: User{userId=null, name='Ananya Iyer', upiId='ananya@oksbi', balance=2500.0, phoneNumber='9123456780'}
```

Demo call without `@RequestBody`:

```bash
curl -i -X POST http://localhost:8080/users/without-request-body-demo \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ananya Iyer",
    "upiId": "ananya@oksbi",
    "balance": 2500.0,
    "phoneNumber": "9123456780"
  }'
```

Expected response:

```json
{
  "userId": null,
  "name": null,
  "upiId": null,
  "balance": null,
  "phoneNumber": null
}
```

Expected controller console output:

```text
User received without @RequestBody: User{userId=null, name='null', upiId='null', balance=null, phoneNumber='null'}
```

## H2 Database Usage

The project uses an in-memory H2 database, so it is lightweight and easy to run without installing MySQL or PostgreSQL. Spring Data JPA creates the tables automatically from the `@Entity` classes. Because this is an in-memory database, data is reset when the application restarts.

Useful H2 console queries:

```sql
SELECT * FROM USER;
SELECT * FROM TRANSACTION;
```

## Screenshots

### USER table before data

![USER table before data](screenshots/h2-user-table-empty.png)

### TRANSACTION table before data

![TRANSACTION table before data](screenshots/h2-transaction-table-empty.png)

### USER table after API testing

![USER table after API testing](screenshots/h2-user-table-after-data.png)

### TRANSACTION table after API testing

![TRANSACTION table after API testing](screenshots/h2-transaction-table-after-data.png)

The same screenshots and write-up answers are also included in the submission document: [PayFlow_Writeup.docx](PayFlow_Writeup.docx). A Markdown source copy is available at [PayFlow_Writeup.md](PayFlow_Writeup.md).

## SQL Logs Explanation

The property below enables SQL logging:

```properties
spring.jpa.show-sql=true
```

When the app starts, Hibernate prints generated DDL similar to:

```sql
create table user (
    balance float(53),
    user_id bigint generated by default as identity,
    name varchar(255),
    phone_number varchar(255),
    upi_id varchar(255),
    primary key (user_id)
);
```

```sql
create table transaction (
    amount float(53),
    transaction_id bigint generated by default as identity,
    note varchar(255),
    receiver_upi_id varchar(255),
    sender_upi_id varchar(255),
    primary key (transaction_id)
);
```

The exact formatting may differ by Hibernate and H2 version, but the important part is that JPA creates both tables from the Java entities and maps camelCase fields like `upiId` and `phoneNumber` to snake_case columns like `upi_id` and `phone_number`.

## Spring Boot Features Explanation

Spring Boot provides an embedded server, auto-configuration, and production-ready defaults. In PayFlow, the embedded Tomcat server starts the REST API without manually deploying a WAR file. Auto-configuration detects Spring Web, Spring Data JPA, and H2 on the classpath and configures MVC, repositories, and the database connection. Production-ready defaults give a sensible project structure, dependency management, JSON handling, logging, and application startup behavior.

## Embedded Server Explanation

PayFlow runs with embedded Tomcat from `spring-boot-starter-web`. That means `mvn spring-boot:run` starts the server directly from the application. No external Tomcat installation or manual deployment is needed.

## Auto Configuration Explanation

Spring Boot looks at dependencies in `pom.xml` and configures matching beans automatically. Because PayFlow includes Spring Web, it configures Spring MVC and the Dispatcher Servlet. Because it includes Spring Data JPA and H2, it configures an entity manager, transaction manager, repositories, and an H2 datasource.

## Production Ready Defaults Explanation

Spring Boot gives good defaults for dependency versions, logging, JSON serialization, error handling, and application startup. PayFlow benefits from this because the project can focus on entities, repositories, services, and controllers instead of framework setup. These defaults make the app easier to run from a fresh clone.

## JPA Derived Query Explanation

`findByUpiId(String upiId)` is a derived query method. Spring Data JPA reads the method name, sees `findBy`, then maps `UpiId` to the `upiId` field of the `User` entity. It generates SQL similar to:

```sql
select u1_0.user_id, u1_0.balance, u1_0.name, u1_0.phone_number, u1_0.upi_id
from user u1_0
where u1_0.upi_id = ?
```

The `?` placeholder means the actual value is supplied later as a prepared-statement parameter. For example, when the API calls `findByUpiId("priya@okaxis")`, JPA safely binds that value to the placeholder.

## JPQL vs Native SQL Comparison

Derived query methods are best for simple lookups because they are readable and need no query string. JPQL with `@Query` is useful when the query is more custom but still should be written in terms of Java entity names and fields, such as `SELECT u FROM User u WHERE u.balance > :amount`. Native SQL is least preferred because it depends on database-specific table and column names, which makes the code harder to refactor and less portable across databases.

## Request Lifecycle Explanation

When `curl` sends `POST /users`, the request first reaches the embedded Tomcat server. Tomcat forwards it to Spring MVC's Dispatcher Servlet, which acts as the front controller for web requests. The Dispatcher Servlet uses handler mappings to find `UserController#createUser`, then a Handler Adapter invokes that method with the converted request body. The controller calls `UserService`, the service calls `UserRepository`, and JPA persists the user in H2.

## Serialization Explanation

Spring Boot uses Jackson to convert JSON request bodies into Java objects and Java objects back into JSON responses. When the request contains `{"name":"Priya","upiId":"priya@okaxis"}`, Jackson matches JSON keys to Java property names like `name` and `upiId`. If the JSON key is `upi_id` instead of `upiId`, Jackson will not map it by default in this project, so the `upiId` field can remain `null`. To support snake_case JSON keys, we would configure a Jackson naming strategy or add explicit JSON property annotations.

## Stateless REST Explanation

Stateless means each HTTP request contains everything the server needs to process it, and the server does not depend on memory from a previous request. `POST /transactions` receives sender UPI ID, receiver UPI ID, amount, and note in the request body each time. This matters for scaling because if PayFlow runs on three servers behind a load balancer, any server can process the next request. The database remains the shared durable source of truth.

## Persistence Explanation

PayFlow stores users and transactions in H2 through JPA instead of keeping them in a Java `List`. If transactions were stored only in a `List`, all records would disappear when the server restarted. That is unacceptable for a payments app because payment history must survive restarts, crashes, and deployments. A database gives the application persistent storage and a reliable record of what happened.

## RequestBody Demonstration

With `@RequestBody`, Spring reads the JSON payload and asks Jackson to create a populated `User` object before the controller method runs. Without `@RequestBody`, Spring treats the method parameter like a regular model object and does not read the raw JSON body into it. The result is that fields such as `name`, `upiId`, `balance`, and `phoneNumber` are `null` because they were never bound from the JSON request body. This is why JSON-based POST APIs should use `@RequestBody`.

This project includes a dedicated demo endpoint, `POST /users/without-request-body-demo`, only for this assignment proof. It accepts the same JSON body but intentionally does not annotate the `User` parameter with `@RequestBody`, so the returned object shows null fields. The actual production-style user registration endpoint remains `POST /users`.

## Conceptual Write-Up Answers

### 1. Request lifecycle

When `curl` sends `POST /users`, the HTTP request first reaches the embedded Tomcat server. Tomcat passes the request to Spring MVC's Dispatcher Servlet, which is the central front controller in Spring MVC. The Dispatcher Servlet finds the matching controller method through handler mappings, and a Handler Adapter invokes `UserController#createUser`. Before the method runs, Spring uses message converters to prepare the `User` argument from the JSON request body.

### 2. Serialisation

Jackson is the library that converts JSON into a Java `User` object when `@RequestBody` is used. It matches JSON keys to Java bean property names, so `upiId` maps to the `setUpiId` setter. If the JSON key is `upi_id` instead of `upiId`, this project does not map it automatically, so the Java field may stay `null`. Supporting `upi_id` would require a Jackson snake_case naming strategy or an annotation like `@JsonProperty("upi_id")`.

### 3. Spring Boot features

The three Spring Boot features are embedded server, auto-configuration, and production-ready defaults. The embedded server is visible when PayFlow starts Tomcat through `mvn spring-boot:run`. Auto-configuration creates MVC, JPA, repository, and H2 database beans based on the dependencies in `pom.xml`. Production-ready defaults appear in logging, dependency version management, JSON handling, and the predictable startup behavior of the app.

### 4. Spring vs Spring Boot

With plain Spring, PayFlow would need more manual setup for Dispatcher Servlet registration, web configuration, dependency versions, database configuration, JPA setup, and server deployment. Spring Boot handles those automatically based on starters and `application.properties`. It also provides an embedded server, so the app can run directly without deploying to external Tomcat. This reduces boilerplate and lets the project focus on business features.

### 5. Stateless REST

Stateless REST means the server does not rely on stored request-specific memory between calls. Each `POST /transactions` request includes the sender, receiver, amount, and note needed to save that transaction. This matters when running three servers behind a load balancer because any one of those servers can handle the next request. The shared database stores the durable state, not one specific server's memory.

### 6. Persistence

If transactions were stored in a Java `List`, they would exist only in application memory. Restarting the server would erase the list and all transaction history. That is unacceptable for a payments app because users and auditors need a reliable record of transfers. Storing transactions in a database makes the records persistent beyond the lifetime of a single Java process.
