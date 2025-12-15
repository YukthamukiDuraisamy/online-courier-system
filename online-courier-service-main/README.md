# Online Courier Service Application

A professional, enterprise-grade courier service management system built with Spring Boot.

## Features

- **User Management**: Support for multiple user roles (Admin, Customer, Agent)
- **Shipment Tracking**: Real-time shipment status tracking
- **Route Optimization**: Dijkstra's algorithm implementation for optimal route planning
- **Async Notifications**: Non-blocking notification system for better performance
- **JWT Authentication**: Secure token-based authentication
- **RESTful API**: Well-structured REST endpoints
- **H2 Database**: In-memory database for quick testing and development

## Technology Stack

- **Framework**: Spring Boot 3.1.5
- **Language**: Java 17+
- **Build Tool**: Maven
- **Database**: H2 (In-memory)
- **Security**: Spring Security + JWT
- **ORM**: Spring Data JPA / Hibernate

## Project Structure

```
online-courier-service/
├── src/
│   └── main/
│       ├── java/com/courier/
│       │   ├── CourierServiceApplication.java
│       │   ├── config/
│       │   │   └── SecurityConfig.java
│       │   ├── controller/
│       │   │   └── ShipmentController.java
│       │   ├── model/
│       │   │   ├── Shipment.java
│       │   │   ├── ShipmentStatus.java
│       │   │   ├── User.java
│       │   │   └── UserRole.java
│       │   ├── repository/
│       │   │   ├── ShipmentRepository.java
│       │   │   └── UserRepository.java
│       │   ├── service/
│       │   │   ├── NotificationService.java
│       │   │   └── ShipmentService.java
│       │   └── util/
│       │       ├── Dijkstra.java
│       │       └── JwtUtil.java
│       └── resources/
│           └── application.properties
└── pom.xml
```

## Prerequisites

Before running the application, ensure you have the following installed:

1. **Java Development Kit (JDK) 17 or higher**

   - Check version: `java -version`
   - Download from: https://www.oracle.com/java/technologies/downloads/

2. **Apache Maven 3.6+**

   - Check version: `mvn -version`
   - Download from: https://maven.apache.org/download.cgi

   **Installing Maven on Windows:**

   ```powershell
   # Using Chocolatey (requires admin rights)
   choco install maven

   # Using winget (requires admin rights)
   winget install --id=Apache.Maven -e

   # Manual Installation:
   # 1. Download Maven from https://maven.apache.org/download.cgi
   # 2. Extract to C:\Program Files\Maven
   # 3. Add C:\Program Files\Maven\bin to PATH
   # 4. Restart your terminal
   ```

## Getting Started

### 1. Clone or Navigate to the Project

```bash
cd d:\projects\Vishnu\online-corrier
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

Alternatively, you can run the JAR file:

```bash
java -jar target/online-courier-service-1.0.0.jar
```

### 4. Access the Application

- **API Base URL**: `http://localhost:8080/api`
- **H2 Console**: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:courierdb`
  - Username: `sa`
  - Password: (leave empty)

## API Endpoints

### Shipment Management

| Method | Endpoint                         | Description              | Role Required |
| ------ | -------------------------------- | ------------------------ | ------------- |
| POST   | `/api/shipments/book`            | Book a new shipment      | CUSTOMER      |
| GET    | `/api/shipments/track/{id}`      | Track shipment status    | Public        |
| POST   | `/api/shipments/assign`          | Assign shipment to agent | ADMIN         |
| PUT    | `/api/shipments/{id}/status`     | Update shipment status   | ADMIN/AGENT   |
| GET    | `/api/shipments/my-shipments`    | Get customer shipments   | CUSTOMER      |
| GET    | `/api/shipments/agent/{agentId}` | Get agent shipments      | ADMIN/AGENT   |

### Example API Requests

**Book a Shipment:**

```bash
curl -X POST http://localhost:8080/api/shipments/book \
  -H "Content-Type: application/json" \
  -d '{
    "origin": "New York",
    "destination": "Los Angeles",
    "recipientName": "John Doe"
  }'
```

**Track a Shipment:**

```bash
curl http://localhost:8080/api/shipments/track/1
```

## Configuration

Key configuration properties in `application.properties`:

- **Server Port**: `server.port=8080`
- **Database**: H2 in-memory database
- **JWT Secret**: Configurable via `jwt.secret`
- **JWT Expiration**: Configurable via `jwt.expiration` (default: 10 hours)

## Development

### Running Tests

```bash
mvn test
```

### Building for Production

```bash
mvn clean package -DskipTests
```

The JAR file will be created in the `target/` directory.

## Shipment Status Flow

```
PENDING → ASSIGNED → IN_TRANSIT → DELIVERED
   ↓
CANCELLED (at any stage)
```

## User Roles

- **ROLE_ADMIN**: Full system access, can assign shipments to agents
- **ROLE_CUSTOMER**: Can book and track own shipments
- **ROLE_AGENT**: Can update shipment status and view assigned shipments

## Route Optimization

The application includes Dijkstra's algorithm implementation for finding the shortest delivery routes. This can be extended to optimize delivery paths based on:

- Distance
- Time
- Cost
- Traffic conditions

## Future Enhancements

- [ ] Real-time notifications using WebSocket
- [ ] Payment gateway integration
- [ ] Mobile app support
- [ ] GPS tracking integration
- [ ] Advanced analytics dashboard
- [ ] Multi-language support
- [ ] Email/SMS notifications
- [ ] PostgreSQL/MySQL support for production

## Troubleshooting

### Maven Not Found

If you get "mvn: command not found" error:

1. Install Maven using the instructions above
2. Verify installation: `mvn -version`
3. Restart your terminal

### Port Already in Use

If port 8080 is busy, change it in `application.properties`:

```properties
server.port=8081
```

### Java Version Issues

Ensure you're using Java 17 or higher:

```bash
java -version
```

## License

This project is a professional demonstration application.

## Contact

For questions or support, please contact the development team.

---

**Built with ❤️ using Spring Boot**
