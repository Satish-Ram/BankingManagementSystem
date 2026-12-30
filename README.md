# 🏦 Banking Management System

A RESTful Banking Management System developed using **Java, Spring Boot, Spring Security, JWT Authentication, Hibernate, and MySQL**.

This project provides banking operations such as customer management, account creation, deposits, withdrawals, fund transfers, and transaction history with secure authentication.

## 🚀 Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Programming Language |
| Spring Boot | Backend Framework |
| Spring Security | Application Security |
| JWT | Token-Based Authentication |
| Spring Data JPA | Database Operations |
| Hibernate | ORM Framework |
| MySQL | Database |
| Maven | Build Management |
| Swagger / OpenAPI | API Documentation |
| Postman | API Testing |
| STS | Development IDE |

## ✨ Features

### 👤 Customer Management
- Register new customers.
- Customer login.
- View and manage customer information.
- Password encryption using BCrypt.

### 💳 Account Management
- Create bank accounts.
- View account details.
- Search accounts.
- Block and unblock accounts.

### 💰 Banking Operations
- Deposit money.
- Withdraw money.
- Transfer money between accounts.
- Check account balance.

### 📜 Transaction Management
- Maintain transaction history.
- Record deposits and withdrawals.
- Record fund transfers.
- Track transaction details.

### 🔐 Security
- Spring Security integration.
- JWT-based authentication.
- BCrypt password hashing.
- Stateless session management.
- Protected REST APIs.

### ⚙️ Additional Features
- Global exception handling.
- DTO validation.
- Duplicate record prevention.
- Pagination and sorting.
- Logging and audit trail.
- Swagger API documentation.

## 📁 Project Structure

```text
BankingManagementSystem
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.banking
│   │   │       ├── config
│   │   │       ├── controller
│   │   │       ├── dto
│   │   │       ├── entity
│   │   │       ├── exception
│   │   │       ├── repository
│   │   │       ├── security
│   │   │       └── service
│   │   │
│   │   └── resources
│   │       └── application.properties
│   │
│   └── test
│
├── postman
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 🛠️ Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/Satish-Ram/BankingManagementSystem.git
```

### 2. Open the Project

- Open Spring Tool Suite (STS).
- Select File → Import → Existing Maven Projects.
- Choose the cloned project folder.
- Click Finish.
- Wait for Maven dependencies to download.

### 3. Create MySQL Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE banking_db;
```

### 4. Configure Database

Update your `application.properties` file:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Use your own MySQL credentials. Never upload actual passwords to GitHub.

### 5. Configure JWT Secret

Set a secure Base64-encoded JWT secret in your environment variable:

```text
JWT_SECRET=YOUR_BASE64_SECRET
```

Configure these properties:

```properties
app.jwt.secret=${JWT_SECRET}
app.jwt.expiration=900000
```

### 6. Run the Application

Run the main Spring Boot application class from STS.

Or use Maven:

```bash
mvn spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

## 📖 API Documentation

After starting the application, open Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## 🧪 API Testing

Use Postman to test the REST APIs.

Main operations:

- Customer registration
- Customer login
- Account creation
- Deposit
- Withdrawal
- Fund transfer
- Transaction history
- Account blocking and unblocking

For protected APIs, use:

```text
Authorization: Bearer YOUR_JWT_TOKEN
```

## 🎯 Learning Outcomes

Through this project, I practiced:

- Building RESTful APIs using Spring Boot.
- Implementing CRUD operations.
- Working with MySQL and Hibernate.
- Managing entity relationships.
- Implementing JWT authentication.
- Handling exceptions and validations.
- Testing APIs using Postman.
- Documenting APIs using Swagger.

## 👨‍💻 Developer

**Satish Ram**

MCA Graduate | Aspiring Java Developer

GitHub: [Satish-Ram](https://github.com/Satish-Ram)

Project Repository: [BankingManagementSystem](https://github.com/Satish-Ram/BankingManagementSystem)

---

⭐ If you find this project useful, feel free to star the repository.

**Note:** This project is developed for educational and learning purposes. It is not intended for real banking or financial transactions.
