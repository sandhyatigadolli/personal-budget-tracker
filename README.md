# Personal Budget Tracker

A full-stack web app to record income and expenses, set spending goals and view spending on a dashboard and report.

**Live demo:** https://personal-budget-tracker1.onrender.com

> The backend runs on a free plan, so the first request after a break may take a minute or more. Please use demo data only.

## Features

- Sign up and log in with JWT authentication; passwords hashed using BCrypt
- Each user can access only their own data
- Password reset with a hashed, 15-minute, single-use token (development mode)
- Add, edit and delete income entries and expenses
- Weekly or monthly periods: expenses and goals use Monday to Sunday or the calendar month; income runs from its chosen start date
- Spending goals (one per period), with a warning when spending goes above the goal
- Dashboard with spending totals and charts
- Expense report with a category pie chart and a next-month estimate from a straight-line trend (needs two months of data)

## Tech Stack

| Layer | Technology |
| --- | --- |
| Frontend | React 19, React Router, Material UI, Recharts, Axios |
| Backend | Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA |
| Database | MySQL locally; TiDB Cloud (MySQL-compatible) in the live demo |
| Auth | Stateless JWT (24-hour expiry), Spring Security |
| Build and deployment | Maven, npm, Docker, Render |

## Architecture

```
React (Render Static Site)
        |  REST / JSON over HTTPS, JWT in the Authorization header
        v
Spring Boot in Docker (Render Web Service)
  Controller -> Service -> Repository (JPA)
        |  TLS
        v
TiDB Cloud (MySQL-compatible)
```

## Project Structure

```
backend/backend/src/main/java/com/expensetracker/backend/
  config/       security and CORS
  controller/   REST endpoints
  service/      business logic
  repository/   database queries
  model/        JPA entities
  security/     JWT utility and filter
  dto/          response objects
frontend/src/
  pages/        screens
  context/      login state
  services/     API calls
```

## Getting Started

### Prerequisites

- Java 17 or later
- Node.js 18 or later, with npm
- MySQL 8

### 1. Clone and create the database

```bash
git clone https://github.com/sandhyatigadolli/personal-budget-tracker.git
cd personal-budget-tracker
```

```sql
CREATE DATABASE personal_budget_tracker;
```

### 2. Run the backend

macOS / Linux:

```bash
cd backend/backend
export DB_URL=jdbc:mysql://localhost:3306/personal_budget_tracker
export DB_USERNAME=your_user
export DB_PASSWORD=your_password
export JWT_SECRET=replace_with_a_random_string_of_32_or_more_characters
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
cd backend\backend
$env:DB_URL="jdbc:mysql://localhost:3306/personal_budget_tracker"
$env:DB_USERNAME="your_user"
$env:DB_PASSWORD="your_password"
$env:JWT_SECRET="replace_with_a_random_string_of_32_or_more_characters"
.\mvnw.cmd spring-boot:run
```

Hibernate creates or updates the tables on startup. The API runs on `http://localhost:8080`.

### 3. Run the frontend

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:3000`.

### Password reset in development

No email service is connected. After "Forgot Password", copy the reset link from the backend console (in the live demo it appears only in the server logs).

### Tests

```bash
cd backend/backend && ./mvnw test      # uses an in-memory H2 database
cd frontend && npm test -- --watchAll=false
```

## Deployment

| Part | Service | URL |
| --- | --- | --- |
| Frontend | Render Static Site | https://personal-budget-tracker1.onrender.com |
| Backend | Render Web Service, built with `backend/backend/Dockerfile` | https://personal-budget-tracker-dzni.onrender.com |
| Database | TiDB Cloud Starter | private |

| Variable | Set on | Purpose |
| --- | --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Backend | Database connection |
| `JWT_SECRET` | Backend | Signs login tokens |
| `FRONTEND_URL` | Backend | Allowed CORS origin and reset link address |
| `REACT_APP_API_URL` | Frontend | Backend URL ending in `/api` |

The static site uses a rewrite rule from `/*` to `/index.html` so that page refresh works.

## API Overview

All endpoints except signup, login and password reset need `Authorization: Bearer <token>`.

| Area | Method and path |
| --- | --- |
| Auth | `POST /api/auth/signup`, `/login`, `/forgot-password`, `/reset-password`; `GET /api/auth/profile/me` |
| Income | `POST /api/incomes`; `GET /api/incomes/user/{userId}`; `PUT`, `DELETE /api/incomes/{id}` |
| Expenses | `POST /api/expenses`; `GET /api/expenses/user/{userId}`; `GET /api/expenses/user/{userId}/total`; `PUT`, `DELETE /api/expenses/{id}` |
| Goals | `POST /api/goals`; `GET /api/goals/user/{userId}`; `GET /api/goals/user/{userId}/period`; `PUT`, `DELETE /api/goals/{id}` |
| Dashboard | `GET /api/dashboard/{summary, daily, monthly, yearly, category}/{userId}` |
| Summary | `GET /api/summary?type=WEEKLY` or `MONTHLY` |
| ML (needs external service) | `GET /api/ml/suggested-goal`, `/detect-anomaly` |

## Database

You only create an empty database. On startup, Hibernate reads the `@Entity` classes in `model/` and creates or updates the tables (`spring.jpa.hibernate.ddl-auto=update`).

| Table | Stores |
| --- | --- |
| `users` | name, email (unique), phone, password hash, reset token hash and expiry |
| `income` | amount, type, description, period, start and end date, user id |
| `expenses` | amount, type, description, period, start and end date, spent date, user id |
| `goals` | amount, period, start and end date, user id; unique per user, period and start date |

Records link to a user through `user_id`. Ownership is enforced in the application; there are no foreign key constraints yet.

## Design Decisions

- The user id is read from the verified token, never trusted from the request body
- A database unique constraint prevents two goals for the same period, even with concurrent requests
- Only a hash of each password reset token is stored
- Dashboard totals are based on the day the money was spent

## Known Limitations

- The token is kept in `localStorage`, so a cross-site scripting flaw could expose it
- Tokens cannot be revoked before expiry, including after a password reset
- No rate limiting on login or password reset
- Reset links are logged, not emailed
- Creating expenses and income is not idempotent: a retried request creates a duplicate
- The free backend sleeps when idle
- `/api/ml` endpoints expect a separate service on port 8000 that is not in this repository

## Planned Improvements

- Email delivery for reset links, and rate limiting
- Idempotency keys for create requests
- Foreign keys and versioned database migrations (Flyway)
- Show income and remaining balance on the dashboard
- Docker Compose setup for local development

## Author

Sandhya Tigadolli ([GitHub](https://github.com/sandhyatigadolli))
