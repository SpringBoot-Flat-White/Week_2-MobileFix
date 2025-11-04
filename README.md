# MobileFix - Mobile Device Repair Management System

A full-stack Spring Boot web application for managing mobile device repair orders with role-based access control (RBAC).

## 📋 Overview

**MobileFix** is an enterprise-grade, functional prototype designed to demonstrate modern Java/Spring Boot development practices including:
- Layered architecture (View → Controller → Service → Repository → Database)
- Spring Security with role-based access control
- RESTful API design with proper HTTP semantics
- Comprehensive business logic validation
- Unit testing for critical service operations

### Key Features

- **Multi-role Authentication**: Support for USER, TECH, and ADMIN roles
- **Order Lifecycle Management**: PENDING → IN_PROGRESS → READY → DELIVERED | CANCELED
- **Technician Assignment**: ADMIN can assign technicians to repair orders
- **Tech Notes**: Technicians can add notes during repair process
- **Device Catalog**: CRUD operations for managing mobile device inventory
- **User Management**: ADMIN can create and manage users
- **Role-based Views**: Customized dashboards for each role
- **H2 Database**: In-memory database for development/testing

## 🛠️ Technology Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Java 21 |
| **Framework** | Spring Boot 3.5.7 |
| **Web Layer** | Spring Web MVC, JSP |
| **Security** | Spring Security 6.x |
| **Data** | Spring Data JPA, Hibernate |
| **Database** | H2 (in-memory) |
| **Validation** | Jakarta Validation API |
| **Testing** | JUnit 5, Spring Boot Test |
| **Build** | Maven 3.8+ |

## 📦 Project Structure

```
src/
├── main/
│   ├── java/com/example/mobileFix/
│   │   ├── MobileFixApplication.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java          # Spring Security configuration
│   │   │   ├── WebConfig.java               # Web MVC configuration
│   │   │   └── DataLoader.java              # Initial data loading
│   │   ├── controller/
│   │   │   ├── OrderController.java         # Order REST endpoints
│   │   │   ├── DeviceController.java        # Device REST endpoints
│   │   │   └── UserController.java          # User REST endpoints
│   │   ├── service/
│   │   │   ├── OrderService.java            # Order business logic
│   │   │   ├── DeviceService.java           # Device business logic
│   │   │   └── UserService.java             # User business logic
│   │   ├── repository/
│   │   │   ├── OrderRepository.java         # Order data access
│   │   │   ├── DeviceRepository.java        # Device data access
│   │   │   └── UserRepository.java          # User data access
│   │   ├── model/
│   │   │   ├── User.java                    # User entity
│   │   │   ├── Device.java                  # Device entity
│   │   │   ├── RepairOrder.java             # RepairOrder entity
│   │   │   └── enums/
│   │   │       ├── Role.java                # Role enumeration
│   │   │       └── OrderStatus.java         # OrderStatus enumeration
│   │   ├── dto/
│   │   │   ├── UserDTO.java
│   │   │   ├── DeviceDTO.java
│   │   │   └── OrderDTO.java
│   │   ├── exception/
│   │   │   ├── ResourceNotFoundException.java
│   │   │   ├── BusinessException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   └── util/
│   ├── resources/
│   │   ├── application.properties            # Application configuration
│   │   ├── static/
│   │   │   ├── css/
│   │   │   └── js/
│   │   └── templates/                        # Thymeleaf templates
│   └── webapp/WEB-INF/views/                # JSP views
│       ├── login.jsp
│       ├── dashboard.jsp
│       └── ...
├── test/
│   └── java/com/example/mobileFix/
│       └── service/
│           ├── OrderServiceTest.java        # Order service tests
│           └── DeviceServiceTest.java       # Device service tests
└── pom.xml                                   # Maven configuration
```

## 🚀 Getting Started

### Prerequisites

- Java 21 JDK
- Maven 3.8+
- IDE (IntelliJ IDEA, Eclipse, VS Code recommended)

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd mobileFix
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - Main URL: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:mobilefixdb`
     - Username: `sa`
     - Password: (leave empty)

### Test Users

| Username | Password | Role | Email |
|----------|----------|------|-------|
| user | user123 | USER | john.smith@example.com |
| tech | tech123 | TECH | jane.doe@example.com |
| admin | admin123 | ADMIN | bob.johnson@example.com |

Additional test data includes:
- Pre-loaded devices (Apple iPhone 14 Pro, Samsung Galaxy S23, Google Pixel 7)
- Sample repair orders in various statuses
- Customer, technician, and admin users

## 🔐 Security & Authorization

### Authentication
- Form-based login using Spring Security
- BCrypt password encoding
- Session-based authentication

### Authorization Rules

| Endpoint | GET | POST | PUT | DELETE |
|----------|-----|------|-----|--------|
| `/api/orders` | USER, TECH, ADMIN | USER | TECH, ADMIN | USER, ADMIN |
| `/api/devices` | USER, TECH, ADMIN | ADMIN | ADMIN | ADMIN |
| `/api/users` | ADMIN | ADMIN | ADMIN | ADMIN |

### Role Permissions

**USER (Customer)**
- Create repair orders
- View only their own orders
- Cancel orders (only if PENDING status)

**TECH (Technician)**
- View assigned repair orders
- Update order status (IN_PROGRESS → READY → DELIVERED)
- Add technical notes to orders

**ADMIN (Administrator)**
- View all repair orders
- Assign technicians to orders
- Manage device catalog (CRUD)
- Manage users (CRUD)
- Perform all operations

## 📡 API Endpoints

### Repair Orders API

#### GET /api/orders
Retrieve all orders (filtered by role)
```bash
curl -X GET http://localhost:8080/api/orders?page=0&size=10
```

#### POST /api/orders
Create a new repair order (USER only)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "deviceId": 1,
    "issueDescription": "Screen is cracked and not displaying properly"
  }'
```

#### PUT /api/orders/{id}/status
Change order status (TECH/ADMIN)
```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "IN_PROGRESS",
    "techNotes": "Screen replacement in progress"
  }'
```

#### PUT /api/orders/{id}/assign/{techId}
Assign technician to order (ADMIN only)
```bash
curl -X PUT http://localhost:8080/api/orders/1/assign/2
```

#### DELETE /api/orders/{id}
Delete order (USER: own PENDING orders, ADMIN: any)
```bash
curl -X DELETE http://localhost:8080/api/orders/1
```

### Devices API

#### GET /api/devices
Get all devices
```bash
curl -X GET http://localhost:8080/api/devices
```

#### POST /api/devices
Create device (ADMIN only)
```bash
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{
    "brand": "Apple",
    "model": "iPhone 14 Pro",
    "serialNumber": "SN123456"
  }'
```

#### PUT /api/devices/{id}
Update device (ADMIN only)

#### DELETE /api/devices/{id}
Delete device (ADMIN only)

### Users API

#### GET /api/users
Get all users (ADMIN only)

#### POST /api/users
Create user (ADMIN only)
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "password": "password123",
    "role": "USER",
    "fullName": "New User",
    "email": "user@example.com"
  }'
```

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=OrderServiceTest
```

### Run with Coverage
```bash
mvn test jacoco:report
```

### Test Coverage

The project includes comprehensive unit tests for:
- **OrderServiceTest** (10+ test cases)
  - Order creation and validation
  - Status transitions and validation
  - Technician assignment
  - Tech notes management
  - Order deletion and authorization

- **DeviceServiceTest** (10+ test cases)
  - Device creation and validation
  - Duplicate serial number detection
  - Device updates
  - Device deletion

## 📝 Business Rules

### Order Lifecycle

Valid status transitions:
```
PENDING → IN_PROGRESS → READY → DELIVERED
   ↓
CANCELED (terminal state)
```

**Rules:**
- Orders start with PENDING status
- CANCELED is terminal (cannot transition from CANCELED)
- Cannot revert to previous states
- Cannot transition from DELIVERED

### Order Creation
- Only USER role can create orders
- Issue description: minimum 10 characters
- Device must exist in system
- Customer is set to authenticated user

### Technician Assignment
- Only ADMIN can assign technicians
- Assigned user must have TECH role
- Technicians can update status of assigned orders

### Order Deletion
- USER: can delete own orders with PENDING status only
- ADMIN: can delete any order

## 🔧 Configuration

### application.properties

Key configuration properties:
```properties
server.port=8080
spring.datasource.url=jdbc:h2:mem:mobilefixdb
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
spring.mvc.view.prefix=/WEB-INF/views/
spring.mvc.view.suffix=.jsp
```

## 📊 Error Handling

All endpoints return standardized error responses:

```json
{
  "timestamp": "2025-10-31T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/orders",
  "errors": {
    "issueDescription": "must be at least 10 characters"
  }
}
```

### HTTP Status Codes

| Code | Meaning | Example |
|------|---------|---------|
| 200 | OK | Successful GET/PUT |
| 201 | Created | Successful POST |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Validation error |
| 401 | Unauthorized | Authentication required |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate serial number |
| 500 | Internal Error | Server error |

## 💡 Architecture Highlights

### Layered Architecture
```
View Layer (JSP/Thymeleaf)
        ↓
Controller Layer (@RestController)
        ↓
Service Layer (@Service) - Business Logic
        ↓
Repository Layer (Spring Data JPA)
        ↓
Database Layer (H2)
```

### Key Design Patterns
- **Separation of Concerns**: Each layer has single responsibility
- **Dependency Injection**: Spring manages all dependencies
- **DTO Pattern**: DTOs separate internal model from API contracts
- **Exception Handling**: Global exception handler for consistent error responses
- **Repository Pattern**: Spring Data JPA repositories for data access

## 🐛 Development Tips

### Enable Debug Logging
```properties
logging.level.com.example.mobileFix=DEBUG
logging.level.org.springframework.security=DEBUG
```

### Reset Database
Delete the application and restart. Database is created fresh each time (ddl-auto=create-drop).

### Access H2 Console
Visit http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:mobilefixdb`
- Default user: `sa`
- No password required

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA Documentation](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Jakarta Bean Validation](https://jakarta.ee/specifications/bean-validation/)

## 📄 License

This project is for educational purposes.

## 👥 Authors

- Esteban Riwi

---

**Last Updated**: November 3, 2025
**Version**: 1.0.0-SNAPSHOT
