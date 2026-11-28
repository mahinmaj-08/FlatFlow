# FlatFlow

**A shared household management application for roommates.**

FlatFlow is a web-based application designed to make living with roommates easier by bringing household organization into one place. It helps housemates coordinate chores, track shared expenses, and manage their household together.

Developed as a team project for **CS2043 — Software Development** at the University of New Brunswick.

---

## Features

### User Authentication

- Create an account with a display name, login name, and password.
- Store passwords securely using password hashing.
- Log in using token-based authentication.
- Log out of an active session.

### Household Management

- Create a household.
- Generate a unique household invitation code.
- Join an existing household using an invitation code.
- View household members and their roles.
- Distinguish between household organizers and members.

### Chore Management

- Create chores and assign them to household members.
- Set due dates and track completion status.
- Filter chores by assignee, completion status, or overdue status.
- Mark chores as completed.
- Identify overdue chores automatically.

### Shared Expenses

- Record shared household expenses.
- Select the member who paid.
- Select participating household members.
- Split expenses equally among selected members.
- Distribute leftover cents to ensure accurate expense splitting.
- Calculate individual expense shares and household balances.
- View expense history.

### Household Dashboard

- View personal household balances.
- View pending and overdue chore counts.
- View outstanding chores and their assigned members.
- View household member balances.
- Get an overview of household activity.

### Data Persistence

- Store accounts, sessions, households, chores, and expenses in SQLite.
- Preserve application data across server restarts.

**Development status:** Authentication, household management, chore management, shared expenses, and dashboard functionality are integrated with the Java backend and SQLite database.

---

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java 17, Javalin |
| Database | SQLite, JDBC |
| Build & Dependencies | Apache Maven |
| Testing | JUnit |
| Version Control | Git & GitHub |

---

## Project Structure

```text
FlatFlow/
├── backend/
│   ├── config.json
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/flatflow/
│       │   │   ├── config/
│       │   │   ├── data/
│       │   │   ├── filter/
│       │   │   ├── model/
│       │   │   ├── service/
│       │   │   ├── web/
│       │   │   └── App.java
│       │   └── resources/
│       │       └── schema.sql
│       └── test/
│           └── java/flatflow/
├── frontend/
│   ├── js/
│   ├── index.html
│   ├── register.html
│   ├── household.html
│   ├── dashboard.html
│   ├── chores.html
│   ├── expenses.html
│   └── style.css
└── README.md
```

## System Architecture

FlatFlow follows a layered architecture that separates user interface components, business logic, and database operations.

- **Frontend:** Provides the user interface and communicates with the backend through HTTP requests and JSON.
- **Web layer:** Handles API requests and responses using Javalin controllers.
- **Service layer:** Implements application rules, validation, and business logic.
- **Filter layer:** Provides reusable chore-filtering implementations.
- **Data layer:** Manages database operations through store interfaces and SQLite implementations.
- **Model layer:** Defines application domain objects.
- **Database:** Provides persistent storage using SQLite.

---

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java Development Kit (JDK 17 or later)
- Apache Maven
- Git
- A modern web browser

### 1. Clone the Repository

```bash
git clone https://github.com/mahinmaj-08/FlatFlow.git
cd FlatFlow
```

### 2. Run the Backend

```bash
cd backend
mvn compile exec:java -Dexec.mainClass=flatflow.App
```

### 3. Open FlatFlow

Once the server is running, open:

**http://localhost:8080/**

The Java backend serves the frontend and handles API requests.

### 4. Try the Application

1. Register a new account.
2. Log in with your credentials.
3. Create a household.
4. Copy the generated invitation code.
5. Register another account and join the household using that code.
6. View household members and their roles.
7. Create and assign chores.
8. Filter chores and mark them as completed.
9. Record shared expenses and select participating members.
10. View expense history, household balances, and dashboard statistics.

---

## Running Tests

From the `backend` directory, run:

```bash
mvn clean test
```

The automated test suite covers authentication, household management, chore management, chore filtering, and expense splitting.

| Test Class | Tests Passed |
|---|---:|
| AuthAndHouseholdTest | 4 |
| ChoreAndExpenseTest | 7 |
| ExpenseSplitterTest | 4 |
| ChoreFilterTest | 6 |
| AdditionalChoreFilterTest | 4 |
| **Total** | **25** |

**Latest verified result:**

```text
Tests run: 25
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

### Manual Integration Testing

The application was also tested through the browser to verify:

- Authentication and household management.
- Chore creation, assignment, filtering, and completion.
- Expense recording and equal splitting.
- Leftover-cent handling.
- Household balance calculations.
- Dashboard functionality.
- Data persistence following a server restart.

---

## Git Workflow

We use a branching workflow to keep development organized.

| Branch | Purpose |
|---|---|
| `main` | Integrated, tested project version |
| `develop` | Integration branch for ongoing development |
| `feature/frontend-pages` | Frontend development |
| `feature/backend` | Backend development |
| `feature/filtering` | Additional chore-filtering tests |

Feature branches are merged into `develop`, tested, and then integrated into `main`.

---

## Development Roadmap

- [x] Initialize GitHub repository
- [x] Establish frontend and backend project structure
- [x] Implement user registration and login
- [x] Implement household creation and joining
- [x] Display household members and roles
- [x] Connect authentication and household frontend to backend
- [x] Add automated backend tests
- [x] Merge and publish Increment 1
- [x] Implement chore management API
- [x] Implement chore filtering
- [x] Implement expense management API
- [x] Implement equal expense splitting and balance calculations
- [x] Connect dashboard to backend data
- [x] Expand automated testing
- [x] Perform manual integration testing
- [x] Verify SQLite data persistence
- [x] Complete Increment 2 implementation
- [ ] Further improve user experience and error handling

---

## Contributors

| Team Member | GitHub | Contributions |
|---|---|---|
| Mahin Majid | [@mahinmaj-08](https://github.com/mahinmaj-08) | Frontend development, UI pages, JavaScript API client, frontend/backend integration, Git branch integration, manual integration testing, project documentation |
| Saumya Jaiswal | [@Sj011106](https://github.com/Sj011106) | Java backend, authentication, household services, SQLite persistence, API controllers, chore and expense management, expense splitting, balance calculations, dashboard functionality, unit testing |
| Osheena Jayyne | @osheenaajayyne | Additional unit tests for chore-filtering functionality |

---

## Academic Project

FlatFlow is developed for **CS2043 — Software Development** at the **University of New Brunswick**.

**Current milestone:** Deliverable 4 — Implementation, Increment 2.

The second increment expands the application to include integrated chore management, shared expense management, household balance calculations, and dashboard functionality, supported by automated tests and manual integration testing.

---

**FlatFlow — Making shared living a little simpler.**
