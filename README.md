# Accurate Banking System

## Why Docker? (Project Benefits)
For this project, Docker provides three critical advantages:
1.  **"It Works Everywhere"**: It eliminates the "it works on my machine" problem. The application runs exactly the same on your laptop, the professor's computer, or a cloud server, because the Java version and dependencies are packaged inside the container.
2.  **Simplified Setup**: You don't need to ask someone to install Java 11, Maven, or set up environment variables. They just run `docker run`, and the entire verified environment launches.
3.  **Isolation**: The banking app runs in its own isolated bubble, ensuring it doesn't conflict with other programs on the host machine.

## Architecture Diagrams

### System Architecture
```mermaid
graph TD
    User[User] -->|Interacts with| View[Swing GUI (View)]
    View -->|Sends Actions| Controller[Controllers (Service Layer)]
    Controller -->|Uses| DAO[DAOs (Data Access Layer)]
    DAO -->|Connects via Singleton| DB[PostgreSQL Database]
    Controller -->|Uses| Model[Models (POJOs)]
```

### Class Structure (Simplified)
```mermaid
classDiagram
    class DatabaseConnection {
        -static DatabaseConnection instance
        -Connection connection
        -DatabaseConnection()
        +static getInstance() DatabaseConnection
        +getConnection() Connection
    }
    class AccountDAOImpl {
        +create(Account)
        +findById(Integer)
        +update(Account)
    }
    class AccountService {
        -AccountDAO accountDAO
        +createAccount(Account)
    }
    DatabaseConnection <.. AccountDAOImpl : uses
    AccountDAOImpl --|> AccountDAO
    AccountService ..> AccountDAO : uses
```

## Project Overview

The **Accurate Banking System** is a Java-based desktop application designed to automate and manage essential banking operations across multiple branches. It enables users to register customers, create and manage accounts, and handle transactions such as deposits, withdrawals, transfers, and loans. The system focuses on maintaining accuracy, data consistency, and security while providing a user-friendly interface for daily banking activities.

**Author:** Kevi Nshuti (Requirements Lead)  
**Institution:** Faculty of Information Technology  
**Database:** PostgreSQL  
**Architecture:** MVC (Model-View-Controller) with DAO (Data Access Object)

---

## Features

### Core Functionality
- **User Authentication:** Secure login system with role-based access control (ADMIN, TELLER, MANAGER)
- **Customer Management:** Register and manage customer information with full CRUD operations
- **Account Management:** Create and manage different account types (Savings, Checking, Loan)
- **Transaction Processing:** Handle deposits, withdrawals, transfers, and loan operations
- **Reporting:** Generate transaction reports and account summaries
- **Multi-Branch Support:** Manage operations across different bank branches

### Business Rules (5 Implemented)
1. **No Overdrafts:** Accounts cannot have negative balances
2. **Unique Account Numbers:** Each account has a unique identifier
3. **Branch-Specific Transactions:** Transactions are tracked by branch
4. **Role-Based Access Control:** Users have specific roles with different permissions
5. **Minimum Deposit Check:** All deposits must be positive amounts

### Technical Validations (5 Implemented)
1. **Null Field Check:** Validates that required fields are not empty
2. **Numeric Input Validation:** Ensures numeric fields contain valid numbers
3. **Date Input Validation:** Validates date formats (yyyy-MM-dd)
4. **Email Format Validation:** Ensures valid email addresses
5. **Restricted Roles:** Only allows valid user roles (ADMIN, TELLER, MANAGER)

---

## Technology Stack

- **Java:** JDK 11 or higher
- **Build Tool:** Apache Maven 3.6+
- **Database:** PostgreSQL 12+
- **JDBC:** PostgreSQL JDBC Driver 42.7.1
- **GUI Framework:** Java Swing
- **Security:** BCrypt for password hashing
- **Testing:** JUnit 5

---

## Project Structure

```
accurate-banking-system/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── accuratebank/
│   │   │           ├── Main.java
│   │   │           ├── model/          # Data models (User, Customer, Account, Transaction)
│   │   │           ├── view/           # Swing GUI forms
│   │   │           ├── controller/     # Business logic controllers
│   │   │           ├── dao/            # Data Access Objects
│   │   │           └── util/           # Utility classes (DB connection, Validator)
│   │   └── resources/
│   │       └── database.properties     # Database configuration
│   └── test/
│       └── java/
│           └── com/
│               └── accuratebank/       # Unit tests
├── database/
│   └── schema.sql                      # PostgreSQL database schema
├── pom.xml                             # Maven configuration
├── .gitignore
└── README.md
```

---

## Database Schema

### Tables
1. **users** - System users with authentication and role information
2. **customers** - Bank customers with personal information
3. **accounts** - Bank accounts (savings, checking, loan)
4. **transactions** - Financial transactions

### Key Relationships
- Customers → Accounts (One-to-Many)
- Accounts → Transactions (One-to-Many)
- Users → Transactions (One-to-Many, performed_by)

---

## Setup Instructions

### Prerequisites
1. **Java Development Kit (JDK) 11+**
   ```bash
   java -version
   ```

2. **Apache Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **PostgreSQL 12+**
   - Download from: https://www.postgresql.org/download/
   - Default port: 5432

### Database Setup

1. **Start PostgreSQL service**

2. **Create the database:**
   ```sql
   CREATE DATABASE accurate_banking;
   ```

3. **Run the schema script:**
   ```bash
   psql -U postgres -d accurate_banking -f database/schema.sql
   ```
   
   Or using a PostgreSQL GUI tool (pgAdmin, DBeaver, etc.), connect to the database and execute the `schema.sql` file.

4. **Configure database connection:**
   - Open `src/main/resources/database.properties`
   - Update credentials if needed:
     ```properties
     db.url=jdbc:postgresql://localhost:5432/accurate_banking
     db.user=postgres
     db.password=your_password
     ```

### Build and Run

1. **Clone or navigate to the project directory:**
   ```bash
   cd accurate-banking-system
   ```

2. **Build the project with Maven:**
   ```bash
   mvn clean install
   ```

3. **Run the application:**
   ```bash
   mvn exec:java -Dexec.mainClass="com.accuratebank.Main"
   ```

   Or compile and run manually:
   ```bash
   mvn clean package
   java -jar target/accurate-banking-system-1.0.0.jar
   ```

### Default Login Credentials

⚠️ **Note:** The sample users in the database have placeholder password hashes. You'll need to implement proper BCrypt hashing.

- **Admin:** username: `admin`, password: `admin123`
- **Teller:** username: `teller1`, password: `teller123`
- **Manager:** username: `manager1`, password: `manager123`

---

## Development

### Running Tests
```bash
mvn test
```

### Code Style
- Follow Java naming conventions
- Use meaningful variable and method names
- Add JavaDoc comments for public methods
- Keep classes focused on single responsibilities (SOLID principles)

### Adding New Features
1. Create model classes in `com.accuratebank.model`
2. Implement DAO interfaces in `com.accuratebank.dao`
3. Create controller classes in `com.accuratebank.controller`
4. Design Swing views in `com.accuratebank.view`
5. Update database schema if needed in `database/schema.sql`

---

## GUI Forms (Minimum 4 Required)

1. **LoginView** - User authentication
2. **DashboardView** - Main navigation (to be implemented)
3. **AccountManagementView** - Account CRUD operations (to be implemented)
4. **ReportView** - Transaction reports and summaries (to be implemented)

---

## Dependencies

See `pom.xml` for complete list:
- PostgreSQL JDBC Driver (org.postgresql:postgresql)
- JUnit 5 (org.junit.jupiter:junit-jupiter)
- BCrypt (org.mindrot:jbcrypt)

---

## Project Status

✅ **Completed:**
- Project structure setup
- Database schema with 4 tables
- Model classes (User, Customer, Account, Transaction)
- Utility classes (DatabaseConnection, Validator)
- Basic LoginView GUI
- Maven build configuration
- Git version control initialization

🚧 **To Be Implemented:**
- DAO implementations for all models
- Controller classes for business logic
- Complete GUI forms (Dashboard, Account Management, Reports)
- User authentication with BCrypt
- Full CRUD operations
- Transaction processing logic
- Reporting functionality
- Unit tests

---

## Academic Compliance

This project fulfills the requirements for the Java Mid-Semester Project:
- ✅ Uses MVC and DAO design patterns
- ✅ Implements JDBC API for PostgreSQL connectivity
- ✅ Contains minimum 4 database tables with relationships
- ✅ Implements 5 business rules
- ✅ Implements 5 technical validations
- ✅ Uses Java Swing for GUI
- ✅ Includes JOptionPane for notifications
- ⏳ Will include 4+ forms (currently 1/4)

---

## Contributing

This is an academic project by Kevi Nshuti. For questions or collaboration:
- Contact the Faculty of Information Technology

---

## License

This project is developed for academic purposes as part of coursework requirements.

---

## Troubleshooting

### Database Connection Issues
- Verify PostgreSQL is running
- Check database credentials in `database.properties`
- Ensure the database `accurate_banking` exists
- Verify firewall settings allow localhost:5432

### Build Issues
- Ensure JDK 11+ is installed
- Run `mvn clean install -U` to force dependency updates
- Check Maven settings and repository access

### Runtime Errors
- Check PostgreSQL JDBC driver is in classpath
- Verify database schema is properly initialized
- Check application logs for detailed error messages

---

**Last Updated:** November 10, 2025
