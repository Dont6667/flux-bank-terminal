# 🔧 Технические детали Flux Банк Терминал

## 📋 Обзор проекта

**Flux Банк Терминал** - это полнофункциональная микросервисная банковская система, разработанная как pet-проект для демонстрации навыков разработки на Java. Проект включает в себя современный веб-интерфейс, реальную базу данных PostgreSQL и полную Docker контейнеризацию.

## 🏗️ Архитектурные решения

### Микросервисная архитектура
- **6 независимых сервисов** с четким разделением ответственности
- **API Gateway** для маршрутизации запросов
- **Event-driven communication** между сервисами
- **Database per service** принцип

### Технологический стек

#### Backend
- **Java 17** - Современная версия Java с новыми возможностями
- **Spring Boot 3.x** - Последняя версия фреймворка
- **Spring Data JPA** - ORM для работы с базой данных
- **Spring Security** - Безопасность и аутентификация
- **Maven** - Управление зависимостями и сборка

#### Frontend
- **HTML5** - Семантическая разметка
- **CSS3** - Современные стили с градиентами и анимациями
- **JavaScript ES6+** - Современный JavaScript с async/await
- **Responsive Design** - Адаптивная верстка для всех устройств

#### База данных
- **PostgreSQL 15** - Надежная реляционная БД
- **Redis** - Кеширование и сессии
- **JPA/Hibernate** - ORM для работы с БД

#### Инфраструктура
- **Docker** - Контейнеризация приложений
- **Docker Compose** - Оркестрация микросервисов
- **Multi-stage builds** - Оптимизированные образы
- **Health checks** - Мониторинг состояния сервисов

## 🎯 Ключевые особенности

### 1. Современный веб-интерфейс
- **Градиентные фоны** для современного вида
- **Анимированные уведомления** с CSS3 анимациями
- **Адаптивный дизайн** для всех устройств
- **Интерактивные элементы** с hover эффектами

### 2. Безопасность
- **BCrypt хеширование** PIN кодов
- **Валидация входных данных** на всех уровнях
- **Транзакции** для критических операций
- **CORS настройки** для API безопасности

### 3. Производительность
- **Connection pooling** для БД
- **Кеширование** с Redis
- **Оптимизированные Docker образы**
- **Lazy loading** для JPA сущностей

### 4. Мониторинг и логирование
- **Spring Actuator** для health checks
- **Prometheus** для сбора метрик
- **Grafana** для визуализации
- **Централизованное логирование**

## 📊 Структура проекта

```
banking-terminal-system/
├── account-service/              # Сервис управления счетами
│   ├── src/main/java/
│   │   └── com/banking/account/
│   │       ├── entity/          # JPA сущности
│   │       ├── repository/      # Spring Data репозитории
│   │       ├── service/         # Бизнес-логика
│   │       └── controller/      # REST контроллеры
│   ├── src/main/resources/
│   │   └── application.yml      # Конфигурация
│   ├── Dockerfile              # Docker образ
│   └── pom.xml                 # Maven зависимости
├── card-service/               # Сервис управления картами
├── transaction-service/        # Сервис транзакций
├── product-service/           # Сервис товаров
├── api-gateway/              # API Gateway
├── banking-terminal/         # Веб-терминал
│   ├── src/main/java/
│   │   └── com/banking/terminal/
│   │       ├── controller/    # Веб контроллеры
│   │       ├── service/       # Бизнес-логика
│   │       ├── entity/        # JPA сущности
│   │       └── repository/    # Репозитории
│   └── src/main/resources/
│       └── application.yml    # Конфигурация БД
├── database/
│   └── init.sql              # Инициализация БД
├── monitoring/
│   ├── prometheus.yml        # Конфигурация Prometheus
│   └── grafana-dashboard.json # Дашборд Grafana
├── docker-compose.yml        # Docker Compose
├── start-system.bat         # Скрипт запуска
└── README.md               # Документация
```

## 🔧 Технические решения

### 1. Микросервисная архитектура
```java
// Пример сервиса
@Service
@Transactional
public class AccountService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    public Account createAccount(CreateAccountRequest request) {
        // Бизнес-логика создания счета
    }
}
```

### 2. REST API дизайн
```java
@RestController
@RequestMapping("/api/v1/accounts")
@CrossOrigin(origins = "*")
public class AccountController {
    
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        // Получение всех счетов
    }
    
    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody CreateAccountRequest request) {
        // Создание нового счета
    }
}
```

### 3. JPA сущности
```java
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String accountNumber;
    
    private BigDecimal balance;
    
    @Enumerated(EnumType.STRING)
    private AccountType type;
    
    // Getters, setters, constructors
}
```

### 4. Docker контейнеризация
```dockerfile
# Multi-stage build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . /workspace
RUN mvn -q -DskipTests -f account-service/pom.xml package

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /workspace/account-service/target/account-service-1.0.0.jar app.jar
EXPOSE 8081
CMD ["java", "-jar", "app.jar"]
```

## 🎨 Frontend технологии

### 1. Современный CSS
```css
/* Градиентные фоны */
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

/* Анимации */
@keyframes checkmark {
    0% { transform: scale(0) rotate(0deg); }
    50% { transform: scale(1.2) rotate(180deg); }
    100% { transform: scale(1) rotate(360deg); }
}

/* Адаптивный дизайн */
@media (max-width: 768px) {
    .container { padding: 1rem; }
}
```

### 2. JavaScript ES6+
```javascript
// Async/await для API вызовов
async function apiCall(url, method = 'GET', data = null) {
    try {
        const response = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: data ? JSON.stringify(data) : null
        });
        return await response.json();
    } catch (error) {
        throw new Error(`API Error: ${error.message}`);
    }
}

// Центральные уведомления
function showSuccessNotification(operationType, amount, newBalance) {
    // Анимированные уведомления
}
```

## 🗄️ База данных

### Схема таблиц
```sql
-- Пользователи
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    card_number VARCHAR(20) UNIQUE NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    pin VARCHAR(255) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Транзакции
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    card_number VARCHAR(20) NOT NULL,
    type VARCHAR(50) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    description TEXT,
    balance_after DECIMAL(15,2) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Индексы и оптимизация
```sql
-- Индексы для производительности
CREATE INDEX idx_users_card_number ON users(card_number);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_transactions_card_number ON transactions(card_number);
CREATE INDEX idx_transactions_timestamp ON transactions(timestamp);
```

## 🚀 DevOps и развертывание

### Docker Compose
```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: banking_system
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./database/init.sql:/docker-entrypoint-initdb.d/init.sql

  banking-terminal:
    build: ./banking-terminal
    ports:
      - "8084:8084"
    depends_on:
      - postgres
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/banking_system
```

### Health Checks
```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    @Autowired
    private DataSource dataSource;
    
    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            return Health.up()
                .withDetail("database", "PostgreSQL")
                .withDetail("status", "Connected")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("database", "PostgreSQL")
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}
```

## 📈 Мониторинг и метрики

### Prometheus конфигурация
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'banking-services'
    static_configs:
      - targets: ['api-gateway:8080', 'banking-terminal:8084']
    metrics_path: '/actuator/prometheus'
```

### Grafana дашборд
- **CPU и Memory usage** для всех сервисов
- **Database connections** и query performance
- **API response times** и error rates
- **Custom business metrics** (транзакции, пользователи)

## 🔒 Безопасность

### 1. Аутентификация
```java
@Service
public class AuthenticationService {
    
    public boolean authenticate(String cardNumber, String pin) {
        User user = userRepository.findByCardNumber(cardNumber);
        return user != null && passwordEncoder.matches(pin, user.getPin());
    }
}
```

### 2. Валидация данных
```java
@RestController
@Validated
public class AccountController {
    
    @PostMapping
    public ResponseEntity<Account> createAccount(
        @Valid @RequestBody CreateAccountRequest request) {
        // Валидация через Bean Validation
    }
}
```

### 3. Транзакции
```java
@Service
@Transactional
public class TransactionService {
    
    @Transactional(rollbackFor = Exception.class)
    public void transfer(String fromCard, String toCard, BigDecimal amount) {
        // Атомарная операция перевода
    }
}
```

## 🧪 Тестирование

### Unit тесты
```java
@SpringBootTest
class AccountServiceTest {
    
    @Autowired
    private AccountService accountService;
    
    @Test
    void shouldCreateAccount() {
        // Тест создания счета
    }
}
```

### Integration тесты
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldCreateAccountViaAPI() {
        // Тест API endpoints
    }
}
```

## 📊 Производительность

### Оптимизации
- **Connection pooling** для БД
- **Lazy loading** для JPA
- **Кеширование** с Redis
- **Async processing** для тяжелых операций
- **Compression** для статических ресурсов

### Метрики
- **Response time** < 200ms для API
- **Database queries** оптимизированы
- **Memory usage** < 512MB на сервис
- **Startup time** < 30 секунд

## 🎯 Заключение

**Flux Банк Терминал** демонстрирует:

1. **Современные технологии** - Java 17, Spring Boot 3.x, PostgreSQL
2. **Архитектурные навыки** - Микросервисы, REST API, Docker
3. **Frontend разработку** - HTML5, CSS3, JavaScript ES6+
4. **DevOps практики** - Docker, мониторинг, health checks
5. **Безопасность** - BCrypt, валидация, транзакции
6. **Производительность** - Оптимизация, кеширование, индексы

Этот проект идеально подходит для демонстрации работодателям навыков full-stack разработки на Java.
