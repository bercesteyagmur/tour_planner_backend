# Tour Planner - Backend

This is the backend for the Tour Planner project. It is built with Spring Boot and uses PostgreSQL as the database.

---

## How to run the project

### Step 1 - Create your .env file

Copy the example file and fill in your values:

```bash
cp .env.example .env
```

Open `.env` and fill in the values:

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` - can be anything you want, they just need to match each other. This is only for your own local Postgres container, started in Step 2.
- `JWT_SECRET` - any random string, but it must be **at least 32 characters long** (256 bits). A shorter value starts the app without an error, but every login attempt then fails, because the token signing library requires a 256-bit key. You can generate a safe value with:
  ```bash
  openssl rand -base64 32
  ```
- `OPENROUTESERVICE_API_KEY` - needed to create new tours (it calculates the route and looks up addresses). You can get a free key at [openrouteservice.org](https://openrouteservice.org/dev/#/signup). Without a key, the app still starts and the existing demo tours, their maps, and their logs all work normally, since their route data is already saved in the database. Only creating a *new* tour will fail.

### Step 2 - Start the database

```bash
docker compose up -d
```

This starts PostgreSQL in a Docker container.

### Step 3 - Start the backend

Spring Boot does not load a `.env` file by itself. Load the variables into your shell first, then start the app in the same terminal:

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

If you skip the `source .env` step, the app will fail to start, because `DB_URL`, `JWT_SECRET`, and the other variables will be empty.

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
