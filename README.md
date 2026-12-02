# Smart Dine (DSC5003 Group Project)

Smart Dine is a course project for restaurant ordering and administration. Customers can browse dishes, manage a cart, create and track orders, and view member points. Administrators can manage dishes and categories, process orders, and review sales summaries.

## Repository layout

- `frontend/` — Vue 3 customer and administration interface
- `server/` — Java 17 / Spring Boot 3 REST API
- `db/` — MySQL schema, sample data, and ER notes

## Technology

Vue 3, Vite, Vue Router, Pinia, Element Plus, Axios; Java 17, Spring Boot 3.3.5, MyBatis-Plus, MySQL, JWT; Maven.

## Run locally

Prerequisites: MySQL 8, Java 17, Maven, Node.js (20 LTS recommended), and npm.

### 1. Create the database

From the repository root, import the schema and then sample data. With the MySQL client installed:

```sh
mysql -u root -p < db/schema.sql
mysql -u root -p restaurant_system_db < db/seed.sql
```

The schema creates/selects `restaurant_system_db`. The seed file adds demo categories, dishes, accounts, and related records. Use a local demo database only.

### 2. Configure and start the backend

Set the local database values and JWT secret in PowerShell, then start the API:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/restaurant_system_db?characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-local-mysql-password"
$env:SMARTDINE_JWT_SECRET="replace-with-a-long-random-local-secret"
cd server
mvn spring-boot:run
```

The API listens on `http://localhost:8080`; Swagger UI is at `http://localhost:8080/swagger-ui.html`.

`server/.env.example` lists the variable names. Spring Boot does not automatically load `.env` files: set these variables in the terminal or IDE run configuration.

### 3. Start the frontend

Open a second terminal:

```sh
cd frontend
npm install
npm run dev
```

Open the Vite address printed in the terminal (normally `http://localhost:5173`). Vite proxies `/api` to `http://localhost:8080`.

## Environment variables

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL for MySQL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | Local MySQL password; keep it private |
| `SMARTDINE_JWT_SECRET` | JWT signing secret; set locally and keep it private |

The frontend's `frontend/.env.example` documents `VITE_API_BASE_URL`; local development uses `/api` through the Vite proxy.

## Course deliverables

Source code repository: https://github.com/15468567/smart-dine-5003

video:https://drive.google.com/file/d/1fRoEWDEf3ODTD6U8gQOnyxYmPaLlkoDm/view?usp=drivesdk
