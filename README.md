# Store Management System

## 📊 Статистика покриття та Тестування

| Категорія | Покриття | Статус |
|-----------|----------|--------|
| **AuthService** | 95% | ✅ Passing |
| **StoreService** | 87% | ✅ Passing |

### 🔍 Детальний опис тестів

#### 🔐 AuthServiceSimpleTest
Цей клас фокусується на безпеці та управлінні користувачами:
*   **Успішний вхід та реєстрація**: Перевірка базових сценаріїв створення акаунту та аутентифікації.
*   **Boundary Testing (Граничні умови)**: 
    *   Перевірка поведінки при `null`, порожніх рядках або назвах з пробілів для логіна та пароля.
    *   Обробка довгих імен користувачів (до 255 символів).
*   **Валідація ролей**: Контроль за тим, щоб користувачі реєструвалися лише з дозволеними ролями (Customer/Seller).
*   **Інтеграція хешування**: Перевірка викликів `PasswordUtil` для безпечного збереження паролів.

#### 🛒 StoreServiceSimpleTest
Тестування бізнес-логики магазину та прав доступу:
*   **Каталог**: Перевірка отримання списку товарів та пошуку (Case-insensitive).
*   **Кошик**: 
    *   Додавання товарів та валідація їх наявності в базі.
    *   Очищення кошика.
    *   Розрахунок загальної вартості (включаючи обробку порожнього кошика).
*   **Оформлення замовлення (Checkout)**: 
    *   Успішне створення замовлення для клієнта.
    *   Очищення кошика після завершення покупки.
*   **Адміністрування (Role-Based Access Control)**:
    *   Перевірка, що продавці можуть додавати, оновлювати та видаляти товари.
    *   Блокування спроб клієнтів виконувати дії продавця (`IllegalAccessError`).
    *   Валідація вхідних даних для товарів (наприклад, заборона від'ємних цін).
*   **Управління замовленнями**: Зміна статусу замовлення продавцем.

### 🛠 Запуск тестування
```bash
mvn test
```

---

A web-based store management system written in Java with Javalin framework. It allows customers to browse products, add them to a cart, and place orders, while sellers (admins) can manage inventory and confirm orders. All data is persisted in an H2 database.

## 🧪 Тестування та Покриття (Testing & Coverage)

Проєкт розроблений з акцентом на надійність, що підтверджується високим рівнем покриття бізнес-логіки юніт-тестами.

### Ключові тестові класи:
- **`AuthServiceSimpleTest`**: Перевіряє логіку автентифікації, реєстрації та валідацію вхідних даних (граничні значення для імен користувачів, паролів та ролей).
- **`StoreServiceSimpleTest`**: Тестує повний цикл роботи магазину: перегляд товарів, управління кошиком, оформлення замовлення, а також адміністративні функції (додавання/видалення товарів, підтвердження замовлень) з перевіркою прав доступу.

### Основні аспекти тестування:
- **Boundary Testing**: Перевірка порожніх рядків, null-значень, мінімальних цін (0.01) та довгих назв.
- **Role-Based Access Control (RBAC)**: Тести валідують, що покупці не можуть додавати товари, а продавці — оформлювати замовлення як клієнти.
- **Mocking**: Використання Mockito для ізоляції сервісів від шару DAO та репозиторіїв.
- **State Management**: Перевірка очищення кошика після оформлення замовлення та коректності розрахунку загальної суми.

### Запуск тестів:
```bash
mvn test
```

## Features

- **User Management**: Registration and login for both customers and sellers
- **Product Browsing**: Customers can browse and search the product catalog
- **Shopping Cart**: Add/remove products from cart and proceed to checkout
- **Order Management**: Customers can place orders; sellers can confirm pending orders
- **Inventory Management**: Sellers can add, update, and delete products
- **Data Persistence**: All data stored in H2 in-memory database with schema initialization
- **Security**: BCrypt password hashing and role-based access control
- **Server-Side Rendering**: HTML templates with dynamic variable binding and loop support

## Project Structure

```
src/
├── main/java/com/github/arsenmonets/
│   ├── Application.java                 # Main entry point with Javalin setup
│   ├── controller/
│   │   ├── RouteHandler.java           # HTTP route definitions
│   │   └── StoreController.java         # Request handling and routing
│   ├── service/
│   │   ├── AuthService.java            # Authentication logic
│   │   └── StoreService.java           # Business logic layer
│   ├── dao/
│   │   ├── interfaces (UserDAO, ProductDAO, OrderDAO)
│   │   └── impl/ (implementations using H2 database)
│   ├── models/
│   │   ├── User.java
│   │   ├── Product.java
│   │   └── Order.java
│   ├── repository/
│   │   └── StoreRepository.java         # Data access abstraction
│   ├── database/
│   │   └── DatabaseConnection.java      # Singleton database connection
│   ├── exception/
│   │   └── AuthenticationException.java
│   ├── util/
│   │   └── PasswordUtil.java           # BCrypt hashing utilities
│   └── view/
│       ├── TemplateLoader.java          # Load HTML templates
│       └── TemplateRenderer.java        # Render templates with variable binding
├── resources/templates/
│   ├── home.html, login.html, register.html
│   ├── shop.html, cart.html
│   ├── my-orders.html
│   └── admin-orders.html, admin-products.html
└── test/java/com/github/arsenmonets/service/unit/
    ├── AuthServiceSimpleTest.java       # Юніт-тести авторизації (JUnit 5 + Mockito)
    └── StoreServiceSimpleTest.java      # Юніт-тести бізнес-логіки магазину
```

## Architecture Overview

### Layered Architecture

The application follows a **Layered Architecture** pattern with clear separation of concerns:

```
┌─────────────────────────────────────┐
│   View Layer (HTML Templates)       │  - Dynamic template rendering with ${var} and #foreach loops
├─────────────────────────────────────┤
│   Controller Layer (Javalin Routes) │  - HTTP request handling, routing, session management
├─────────────────────────────────────┤
│   Service Layer (Business Logic)    │  - Use case orchestration, role-based access control
├─────────────────────────────────────┤
│   Repository Layer (DAOs)           │  - Data access abstraction with interfaces
├─────────────────────────────────────┤
│   Database Layer (H2 JDBC)          │  - SQL execution, connection management
└─────────────────────────────────────┘
```

### Design Patterns Used

#### 1. **Singleton Pattern** (Creational)
- **Class**: `DatabaseConnection`
- **Purpose**: Ensures only one database connection instance exists application-wide
- **Implementation**: Private constructor, static `getInstance()` method with lazy initialization and synchronized block for thread safety
- **Benefits**: Centralized connection management, resource efficiency, prevents connection leaks

```java
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() { /* initialization */ }
    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
}
```

#### 2. **DAO (Data Access Object) Pattern** (Structural)
- **Classes**: `UserDAO`, `ProductDAO`, `OrderDAO` (interfaces) with `*DAOImpl` implementations
- **Purpose**: Abstracts database operations and decouples business logic from database details
- **Implementation**: Interface defines contract; implementations use JDBC to interact with H2 database
- **Benefits**: Easy testing with mocks, database independence, cleaner separation of concerns

```java
public interface UserDAO {
    boolean save(User user);
    User findByUsername(String username);
    List<User> findAll();
    boolean update(User user);
    boolean delete(String username);
}

public class UserDAOImpl implements UserDAO {
    private Connection connection;
    // SQL operations...
}
```

#### 3. **Template Method Pattern** (Behavioral)
- **Class**: `TemplateRenderer`
- **Purpose**: Defines skeleton of template rendering process; concrete steps can be redefined by subclasses or methods
- **Implementation**: `render()` method defines steps: load template → process foreach loops → replace variables
- **Benefits**: Reusable rendering pipeline, consistent template processing
- **Key Methods**:
  - `render(String template, Map<String, Object> model)` - Main template method orchestrating the rendering pipeline
  - `processForEach(String html, Map<String, Object> model)` - Concrete step: expands `#foreach(item in collection)...#end` loops
  - `replaceVariables(String html, Map<String, Object> model)` - Concrete step: replaces `${variable}` and `${object.property}` expressions
  - `evaluateExpression(String expr, Map<String, Object> model)` - Supports ternary operators: `${condition ? value1 : value2}`
  - `getNestedValue(String path, Map<String, Object> model)` - Retrieves nested properties via reflection
- **Template Features**:
  - Variable binding: `${username}` → replaced with map value
  - Nested properties: `${user.name}` → calls `user.getName()`
  - Collection loops: `#foreach(item in items)...#end` → iterates with local binding
  - Ternary operators: `${count > 0 ? "has items" : "empty"}` → conditional rendering
  - Truthy evaluation: null=false, Number!=0, String!empty, Collection!empty

```java
public class TemplateRenderer {
    public static String render(String template, Map<String, Object> model) {
        String html = TemplateLoader.load(template);        // Step 1: Load
        html = processForEach(html, model);                 // Step 2: Process loops
        html = replaceVariables(html, model);               // Step 3: Replace variables
        return html;
    }
}
```

#### 4. **MVC (Model-View-Controller) Pattern** (Architectural)
- **Model**: `User`, `Product`, `Order` classes managed via DAOs
- **View**: HTML templates (`home.html`, `shop.html`, `cart.html`, `my-orders.html`, `admin-*.html`)
- **Controller**: `StoreController` routes requests and delegates to services
- **Benefits**: Clear separation of presentation, business logic, and data layers

#### 5. **Facade Pattern** (Structural)
- **Class**: `StoreService` (Service Layer)
- **Purpose**: Provides simplified unified interface to complex subsystems (multiple DAOs, authentication)
- **Implementation**: Single service class coordinates UserDAO, ProductDAO, OrderDAO, and AuthService
- **Benefits**: Hides complexity, provides clean API for controllers

#### 6. **Decorator Pattern** (Structural)
- **Class**: `RouteHandler`
- **Purpose**: Dynamically adds behavior (authentication, error handling, template rendering) to request handlers without modifying original handler code
- **Implementation**: Wraps handler functions with `handle()` and `handleAuthenticated()` methods that add cross-cutting concerns
- **Key Behaviors**:
  - **Exception Handling**: Catches and responds to `NumberFormatException`, `AuthenticationException`, `IllegalAccessError`, `IllegalArgumentException`
  - **Authentication Decoration**: `handleAuthenticated()` wraps handlers and injects authenticated `User` object
  - **Template Rendering Decoration**: `renderWithUser()` and `renderTemplate()` decorate context responses with rendered HTML
- **Benefits**: Separation of concerns, reusable handler decorations, consistent error handling across all routes

```java
public class RouteHandler {
    // Decorator: Adds exception handling to any handler
    public void handle(Context ctx, Consumer<Context> handler) {
        try {
            handler.accept(ctx);
        } catch (AuthenticationException e) {
            respondUnauthorized(ctx, e);
        } catch (IllegalArgumentException e) {
            respondBadRequest(ctx, e);
        } // ... more exception handling
    }
    
    // Decorator: Adds authentication check and error handling
    public void handleAuthenticated(Context ctx, BiConsumer<Context, User> handler) {
        try {
            User user = getSessionUser(ctx);
            if (user == null) {
                ctx.redirect("/login");
                return;
            }
            handler.accept(ctx, user);  // Decorated handler receives authenticated user
        } catch (AuthenticationException e) {
            respondUnauthorized(ctx, e);
        }
    }
    
    // Decorator: Adds user context and template rendering
    public void renderWithUser(Context ctx, String template, Map<String, Object> model) {
        User user = getSessionUser(ctx);
        model.put("user", user);  // Decorates model with user
        ctx.html(TemplateRenderer.render(template, model));  // Renders decorated response
    }
}
```

**Example Usage in StoreController:**
```java
app.get("/shop", ctx -> routeHandler.handle(ctx, this::shop));
// RouteHandler decorates this::shop with error handling

app.post("/checkout", ctx -> routeHandler.handleAuthenticated(ctx, this::checkout));
// RouteHandler decorates this::checkout with authentication check + error handling

private void shop(Context ctx) {
    List<Product> products = storeService.browseProducts();
    Map<String, Object> model = new HashMap<>();
    model.put("products", products);
    routeHandler.renderWithUser(ctx, "shop", model);
    // RouteHandler.renderWithUser decorates response with user + renders template
}
```

## Security Features

- **Password Hashing**: BCrypt with 12 rounds for secure password storage
- **Role-Based Access Control**: Customer vs. Seller roles with enforced permissions at service layer
- **Session Management**: User authentication tracked in HTTP session
- **Input Validation**: Form validation and parameter checking in controllers and services

## How to Run

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Build & Run
```bash
# Clone the repository
git clone https://github.com/ArsenMonets/umlproject.git
cd solidproject

# Build with Maven
mvn clean package

# Run the application
java -cp target/umlproject-1.0-SNAPSHOT.jar com.github.arsenmonets.Application
```

### Access the Application
- Open browser and navigate to `http://localhost:8080`
- Default admin credentials can be created via registration form

## Testing

Проєкт використовує JUnit 5 та Mockito для забезпечення якості коду через тестування бізнес-логіки.

### Unit Tests

#### AuthServiceSimpleTest.java
- Перевірка успішного входу та реєстрації.
- Валідація граничних значень для логіну (null, порожній рядок, пробіли).
- Валідація ролей (дозволені лише "Customer" та "Seller").
- Перевірка обробки довгих імен користувачів (boundary testing).
- Перевірка взаємодії з утилітою хешування паролів через Mockito.

#### StoreServiceSimpleTest.java
- Перевірка перегляду товарів (регістронезалежний пошук).
- Логіка кошика: додавання існуючих товарів, помилка при додаванні неіснуючих, очищення кошика.
- Процес оформлення замовлення (Checkout): успішне завершення клієнтом, заборона для продавця, помилка при порожньому кошику.
- Адміністративні функції: додавання товарів (з валідацією ціни), видалення, оновлення статусу замовлення.
- Перевірка прав доступу (Access Control) для кожного методу сервісу.

### Running Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceSimpleTest

# Run with verbose output
mvn test -X
```

## Design Patterns Summary

| Pattern | Class | Type | Purpose |
|---------|-------|------|---------|
| **Singleton** | DatabaseConnection | Creational | Single database connection instance |
| **DAO** | *DAOImpl | Structural | Database abstraction layer |
| **Facade** | StoreRepository, StoreService | Structural | Simplified unified interface |
| **Decorator** | RouteHandler | Structural | Add authentication, error handling, rendering to handlers |
| **Template Method** | TemplateRenderer | Behavioral | Define rendering skeleton steps |
| **MVC** | StoreController, TemplateRenderer, Models | Architectural | Separation of concerns |
| **Repository** | StoreRepository | Structural | Abstraction over data source |

## SOLID Principles Application

- **Single Responsibility**: Each class has one reason to change (UserDAO handles users, ProductDAO handles products)
- **Open/Closed**: Extensible through interfaces (DAO interfaces); closed to modification
- **Liskov Substitution**: All DAO implementations are substitutable for their interfaces
- **Interface Segregation**: Clients depend on specific DAO interfaces, not monolithic interface
- **Dependency Inversion**: High-level modules depend on abstractions (DAO interfaces), not concrete implementations
