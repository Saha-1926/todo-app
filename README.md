# 📝 Todo List REST API

A complete **Spring Boot + MySQL** backend for a Todo List application.

---

## 🏗️ Project Structure

```
todo-app/
├── src/
│   ├── main/
│   │   ├── java/com/todo/
│   │   │   ├── TodoApplication.java          ← App entry point
│   │   │   ├── controller/
│   │   │   │   └── TodoController.java       ← REST endpoints (HTTP layer)
│   │   │   ├── service/
│   │   │   │   ├── TodoService.java          ← Interface
│   │   │   │   └── TodoServiceImpl.java      ← Business logic
│   │   │   ├── repository/
│   │   │   │   └── TodoRepository.java       ← DB queries (JPA)
│   │   │   ├── model/
│   │   │   │   └── Todo.java                 ← Table definition
│   │   │   └── exception/
│   │   │       ├── ResourceNotFoundException.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       └── application.properties        ← DB config
│   └── test/
│       ├── java/com/todo/
│       │   ├── controller/
│       │   │   └── TodoControllerTest.java   ← API integration tests
│       │   └── service/
│       │       └── TodoServiceTest.java      ← Unit tests
│       └── resources/
│           └── application-test.properties   ← H2 in-memory DB for tests
├── pom.xml                                   ← Maven dependencies
└── README.md
```

---

## ✅ Prerequisites

Before you begin, install these tools:

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 17+ | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| MySQL | 8.0+ | https://dev.mysql.com/downloads/mysql/ |
| Git | Any | https://git-scm.com |

Verify installations:
```bash
java -version     # should say 17 or higher
mvn -version      # should say 3.8 or higher
mysql --version   # should say 8.0 or higher
```

---

## 🗄️ STEP 1 — Set Up MySQL

### Install MySQL (if not already installed)
- **Mac**: `brew install mysql && brew services start mysql`
- **Windows**: Download installer from https://dev.mysql.com/downloads/installer/
- **Ubuntu/Debian**: `sudo apt install mysql-server && sudo systemctl start mysql`

### Create the database
Open your terminal and type:
```bash
mysql -u root -p
```
Enter your MySQL root password. Then run:
```sql
CREATE DATABASE tododb;
-- Optional: create a separate user instead of using root
CREATE USER 'todouser'@'localhost' IDENTIFIED BY 'todopass';
GRANT ALL PRIVILEGES ON tododb.* TO 'todouser'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

> **Note**: The database tables (`todos`) will be created automatically by Spring Boot when you first run the app. You only need to create the database itself.

---

## ⚙️ STEP 2 — Configure the Application

Open `src/main/resources/application.properties` and update the database settings:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tododb?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root           ← change to your MySQL username
spring.datasource.password=your_password  ← change to your MySQL password
```

---

## 🚀 STEP 3 — Run the Application

Navigate to the project folder and run:

```bash
cd todo-app
mvn spring-boot:run
```

You should see output ending with:
```
Started TodoApplication in X.XXX seconds
```

The API is now running at: **http://localhost:8080**

---

## 🌐 API Endpoints

### Base URL: `http://localhost:8080/api/todos`

| Method | URL | Description | Body Required |
|--------|-----|-------------|---------------|
| GET | `/api/todos` | Get all todos | No |
| GET | `/api/todos/{id}` | Get todo by ID | No |
| GET | `/api/todos/search?q=keyword` | Search by title | No |
| GET | `/api/todos/status?completed=true` | Filter by status | No |
| GET | `/api/todos/priority/HIGH` | Filter by priority | No |
| POST | `/api/todos` | Create new todo | Yes |
| PUT | `/api/todos/{id}` | Update a todo | Yes |
| PATCH | `/api/todos/{id}/toggle` | Toggle complete/pending | No |
| DELETE | `/api/todos/{id}` | Delete a todo | No |

### Example Requests (use curl or Postman)

**Create a todo:**
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title": "Buy milk", "description": "From supermarket", "priority": "HIGH"}'
```

**Get all todos:**
```bash
curl http://localhost:8080/api/todos
```

**Update a todo:**
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "Buy oat milk", "completed": false, "priority": "MEDIUM"}'
```

**Toggle complete:**
```bash
curl -X PATCH http://localhost:8080/api/todos/1/toggle
```

**Delete a todo:**
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

### Todo JSON Format

```json
{
  "id": 1,
  "title": "Buy milk",
  "description": "From the supermarket",
  "completed": false,
  "priority": "HIGH",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

Priority values: `LOW`, `MEDIUM`, `HIGH`

---

## 🧪 STEP 4 — Run Tests

Tests use an **H2 in-memory database** — no MySQL needed for tests!

```bash
mvn test
```

You'll see all tests pass with a summary like:
```
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
```

---

## 🔁 STEP 5 — Git & Pull Request Workflow

### Initialize a git repo and make your first commit

```bash
cd todo-app
git init
git add .
git commit -m "feat: initial commit — Todo REST API with Spring Boot"
```

### Push to GitHub

1. Create a new repository on https://github.com (don't add README)
2. Then run:
```bash
git remote add origin https://github.com/YOUR_USERNAME/todo-app.git
git branch -M main
git push -u origin main
```

### Create a Pull Request (PR) workflow

```bash
# Create a feature branch
git checkout -b feature/add-due-date

# Make changes, then commit
git add .
git commit -m "feat: add due date field to Todo"

# Push the branch
git push origin feature/add-due-date
```

Then go to GitHub and click **"Compare & pull request"** to open a PR.

---

## 🗄️ How SQL Works in This Project

Spring Boot uses **JPA (Java Persistence API)** with **Hibernate** to talk to MySQL.

### What happens automatically:
1. You define a Java class `Todo.java` with `@Entity`
2. Hibernate reads it and creates the MySQL table automatically
3. `TodoRepository` gives you SQL operations without writing SQL

### The generated SQL table:
```sql
CREATE TABLE todos (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    completed   BOOLEAN DEFAULT false,
    priority    VARCHAR(10) DEFAULT 'MEDIUM',
    created_at  DATETIME,
    updated_at  DATETIME
);
```

### You can verify in MySQL:
```bash
mysql -u root -p tododb

SHOW TABLES;
DESCRIBE todos;
SELECT * FROM todos;
```

### To see what SQL is being run:
Check the console — Spring Boot logs all SQL when `spring.jpa.show-sql=true`.

---

## 🧩 Architecture Overview

```
HTTP Request
     │
     ▼
TodoController          ← Receives HTTP, returns JSON
     │
     ▼
TodoService             ← Business logic (validate, transform)
     │
     ▼
TodoRepository          ← JPA interface
     │
     ▼
MySQL Database          ← Actual data stored here
```

---

## ❓ Common Issues

**Port 8080 already in use:**
```bash
# Find and kill the process, or change port in application.properties:
server.port=9090
```

**MySQL connection refused:**
- Make sure MySQL is running: `brew services start mysql` (Mac) or `sudo systemctl start mysql` (Linux)
- Check username/password in `application.properties`

**Tests failing with "Table not found":**
- Make sure `src/test/resources/application-test.properties` exists
- Make sure the test class has `@ActiveProfiles("test")`
