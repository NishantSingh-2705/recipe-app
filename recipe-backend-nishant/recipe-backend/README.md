# Recipe Backend API

A robust Spring Boot REST API for managing recipes with advanced features including resilience patterns, circuit breakers, retry mechanisms, and SOLID principles.

## 🚀 Features

- **Recipe Management**: CRUD operations for recipes with full-text search capabilities
- **User Authentication**: JWT-based authentication system
- **Resilience Patterns**: Circuit Breaker and Retry mechanisms for external API calls
- **SOLID Principles**: Clean architecture following SOLID design principles
- **Full-Text Search**: Hibernate Search integration for efficient recipe searching
- **Security**: Spring Security with JWT token authentication
- **API Documentation**: Swagger/OpenAPI 3.0 documentation

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use included Maven wrapper)
- Spring Boot 3.5.7

## 🛠️ Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd recipe-backend
```

### 2. Build the Project

Using Maven wrapper:
```bash
./mvnw clean install
```

Or using Maven directly:
```bash
mvn clean install
```

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

Or:
```bash
java -jar target/recipies-0.0.1-SNAPSHOT.jar
```

The application will start on port **8080** (default Spring Boot port, configurable in `application.properties`).

## 📚 API Endpoints

### Recipe Endpoints

#### Load Recipes from External API
```http
POST /recipe/load
```
Loads recipes from external API into the database with circuit breaker and retry protection.

**Response:**
```json
"Successfully loaded 30 recipes into the DB."
```

#### Search Recipes
```http
GET /recipe/search?query=pasta
```
Searches recipes by name or cuisine.

**Response:**
```json
[
  {
    "id": 1,
    "name": "Pasta Carbonara",
    "cuisine": "Italian",
    "difficulty": "Medium",
    "prepTimeMinutes": 15,
    "cookTimeMinutes": 20,
    "servings": 4,
    "ingredients": [...],
    "instructions": [...],
    "tags": [...],
    "mealType": [...]
  }
]
```

#### Get All Recipes
```http
GET /recipe/all
```
Retrieves all recipes from the database.

#### Get Recipe by ID
```http
GET /recipe/{id}
```
Retrieves a specific recipe by its ID.

### Authentication Endpoints

#### User Signup
```http
POST /auth/signup
Content-Type: application/json

{
  "email": "user@example.com",
  "fullName": "John Doe",
  "password": "securePassword123"
}
```

**Response:**
```json
{
  "message": "User registered successfully!"
}
```

#### User Login
```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "securePassword123"
}
```

**Response:**
```json
{
  "message": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

## 🔒 Security Configuration

The application uses Spring Security with JWT authentication. Currently, all endpoints are open for testing. To enable authentication:

1. Uncomment authentication rules in `SecurityConfig.java`
2. Configure JWT filter in the security chain
3. Include JWT token in request headers: `Authorization: Bearer <token>`

## 🔄 Resilience Patterns

### Circuit Breaker

The application implements Circuit Breaker pattern using Resilience4j to protect external API calls:

- **Failure Rate Threshold**: 50%
- **Wait Duration in Open State**: 30 seconds
- **Sliding Window Size**: 10 calls
- **Minimum Calls**: 3 before circuit opens

**Configuration** (`application.properties`):
```properties
resilience4j.circuitbreaker.instances.recipeApi.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.recipeApi.wait-duration-in-open-state=30s
resilience4j.circuitbreaker.instances.recipeApi.sliding-window-size=10
resilience4j.circuitbreaker.instances.recipeApi.minimum-number-of-calls=3
```

### Retry Mechanism

Automatic retry for failed external API calls:

- **Max Attempts**: 3
- **Wait Duration**: 2 seconds between retries
- **Retry Exceptions**: All exceptions except `IllegalArgumentException`

**Configuration** (`application.properties`):
```properties
resilience4j.retry.instances.recipeApi.max-attempts=3
resilience4j.retry.instances.recipeApi.wait-duration=2s
```

## 🏗️ Architecture & SOLID Principles

### Single Responsibility Principle (SRP)
- `RecipeService`: Handles recipe business logic
- `ExternalRecipeApiService`: Manages external API interactions
- `UserService`: Handles user authentication logic
- `JwtService`: Manages JWT token operations

### Open/Closed Principle (OCP)
- Services are designed to be extended without modification
- Configuration classes allow easy customization

### Liskov Substitution Principle (LSP)
- Repository interfaces can be substituted with different implementations
- Service interfaces follow contract-based design

### Interface Segregation Principle (ISP)
- Focused interfaces for specific responsibilities
- No forced implementation of unused methods

### Dependency Inversion Principle (DIP)
- Services depend on abstractions (interfaces)
- Constructor injection for all dependencies
- Easy to test and mock

## 📁 Project Structure

```
src/main/java/com/example/recipies/
├── configuration/          # Configuration classes
│   ├── ResilienceConfig.java
│   ├── SecurityConfig.java
│   ├── RestTemplateConfig.java
│   ├── UserDetailsConfiguration.java
│   └── GlobalExceptionHandler.java
├── controller/            # REST controllers
│   ├── RecipeController.java
│   └── UserController.java
├── service/              # Business logic services
│   ├── RecipeService.java
│   ├── ExternalRecipeApiService.java
│   ├── UserService.java
│   └── JwtService.java
├── repository/          # Data access layer
│   ├── RecipeRepository.java
│   └── UserRepository.java
├── model/               # Entity classes
│   ├── Recipe.java
│   ├── User.java
│   ├── Ingredient.java
│   ├── Instruction.java
│   ├── Tag.java
│   └── MealType.java
├── filter/              # Security filters
│   └── JwtAuthenticationFilter.java
└── exception/           # Custom exceptions
    └── ResourceNotFoundException.java
```

## 🗄️ Database

The application uses H2 in-memory database for development. H2 Console is available at:
```
http://localhost:8080/h2-console
```

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (empty)

## 📖 API Documentation

Swagger UI is available at:
```
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON specification:
```
http://localhost:8080/v3/api-docs
```

## 🧪 Testing

Run tests with:
```bash
./mvnw test
```

Generate test coverage report:
```bash
./mvnw test jacoco:report
```

## ⚙️ Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=update

# JWT Configuration
jwt.secret=mySuperSecretKeyThatIsAtLeast32CharactersLong!

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

## 🔍 Monitoring & Logging

- Logging level for Resilience4j: `DEBUG` (configurable)
- Application logs include circuit breaker state changes
- Retry attempts are logged for debugging

## 🚨 Error Handling

Global exception handler provides consistent error responses:

```json
{
  "timestamp": "2025-11-06T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Recipe not found with id 999",
  "path": "/recipe/999"
}
```

## 🛡️ Best Practices Implemented

1. **Constructor Injection**: All dependencies injected via constructor
2. **Immutable Dependencies**: Final fields for injected dependencies
3. **Separation of Concerns**: Clear boundaries between layers
4. **Error Handling**: Comprehensive exception handling
5. **Logging**: Structured logging throughout the application
6. **Configuration Management**: Externalized configuration
7. **Resilience**: Circuit breaker and retry for external calls
8. **Security**: JWT-based authentication ready

## 📝 Future Enhancements

- [ ] Rate limiting implementation
- [ ] Caching layer for frequently accessed recipes
- [ ] Database migration scripts
- [ ] Unit and integration test coverage expansion
- [ ] Docker containerization
- [ ] Kubernetes deployment configurations
- [ ] Metrics and monitoring integration (Prometheus, Grafana)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👤 Author

Recipe Backend Team

---

**Note**: This application is configured for development. For production, update security configurations, database settings, and logging levels.

