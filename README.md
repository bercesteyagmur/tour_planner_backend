# Tour Planner - Backend

This is the backend for the Tour Planner project. It is built with Spring Boot and uses PostgreSQL as the database.

---

## How to run the project

### Step 1 - Create your .env file

Copy the example file and fill in your values:

```bash
cp .env.example .env
```

Open `.env` and add your database credentials, API key, and JWT secret.

### Step 2 - Start the database

```bash
docker compose up -d
```

This starts PostgreSQL in a Docker container.

### Step 3 - Start the backend

```bash
./mvnw spring-boot:run
```

The backend runs at `http://localhost:8080`.

### Demo users

Flyway inserts demo users, tours, and tour logs automatically. Use one of these accounts to see prepared demo data immediately:

| Username    | Password |
|-------------|---|
| `testuser1` | `password123` |
| `testuser2` | `password123` |

### Step 4 - Start the frontend

Go to the frontend folder and run:

```bash
cd ../tourplanner-frontend
npm install
npm start
```

The frontend runs at `http://localhost:4200`.

---

## Configuration

All secret values are stored in a `.env` file. This file is never uploaded to git.

The `application.properties` file only contains variable references like `${DB_URL}`. The real values come from the `.env` file.

| Variable | What it is for |
|---|---|
| `DB_URL` | The URL to connect to the PostgreSQL database |
| `DB_USERNAME` | The database username |
| `DB_PASSWORD` | The database password |
| `OPENROUTESERVICE_API_KEY` | API key for calculating routes and geocoding |
| `JWT_SECRET` | Secret key used to create and verify login tokens |

---

## Running tests

```bash
./mvnw test
```
