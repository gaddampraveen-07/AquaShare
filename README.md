# AquaShare – Smart Water Resource Management System

AquaShare is a full-stack, role-based water governance platform connecting **Apartment Managers**, **Residents**, **Tanker Suppliers**, **Drivers**, and **Administrators** to monitor tank reserves, predict shortages, allocate water tankers intelligently, coordinate shared neighborhood orders, and verify deliveries via single-use OTPs.

## Tech Stack
- **Frontend**: React 18 (JavaScript ES6+), Vite, React Router DOM, Axios, Recharts, Lucide React, React Hot Toast, STOMP/SockJS
- **Backend**: Java 21, Spring Boot 3.3.5, Spring Security (JWT + HttpOnly Refresh Cookies), Spring Data JPA / Hibernate, Spring WebSocket (STOMP), Spring Scheduler (`Asia/Kolkata`), Flyway, Swagger/OpenAPI
- **Database**: MySQL 8.0 (30 normalized tables)

## Architecture & Diagrams
- [System Architecture](docs/ARCHITECTURE.md)
- [Database ER Diagram](docs/ER_DIAGRAM.md)
- [Flyway Schema](backend/src/main/resources/db/migration/V1__init_schema.sql) & [Hyderabad Seed Data](backend/src/main/resources/db/migration/V2__seed_hyderabad_data.sql)
- [Postman Collection](postman/AquaShare.postman_collection.json)

## Demo Accounts (Development Seed — Password: `AquaShare@123`)
| Role | Email | Notes |
| --- | --- | --- |
| Apartment Manager | `manager.jubilee@aquashare.in` | Jubilee Crest Residency (2,000L / 10,000L, CRITICAL 4.0h alert) |
| Apartment Manager | `manager.gachibowli@aquashare.in` | Gachibowli Lakeview Towers |
| Resident | `resident1@aquashare.in` | Flat A-101, Jubilee Crest Residency |
| Tanker Supplier | `supplier.deccan@aquashare.in` | Deccan Pure Water Tankers (Approved, 4 tankers) |
| Driver | `driver1@aquashare.in` | Assigned to `TS09UB1101` (5,000L) |
| Administrator | `admin@aquashare.in` | Platform administration & approvals |

Resident Invitation Codes (for public `/register` as Resident): `JUBILEE-2026`, `GACHIBOWLI-2026`, `MADHAPUR-2026`, `KONDAPUR-2026`, `BANJARA-2026`.

## Local Development Setup
1. Copy `.env.example` to `.env` and configure MySQL credentials (`DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`).
2. Start MySQL 8.0 on `localhost:3306` (Flyway automatically creates/migrates `aquashare_db`).
3. Start the Backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   - Backend API: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html`
   - Health Check: `http://localhost:8080/actuator/health`
4. Start the Frontend:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   - Frontend: `http://localhost:5173`

## Running with Docker Compose
```bash
cp .env.example .env
docker compose up --build
```

## Running Automated Tests
```bash
cd backend
mvn test
```
Tests run against an isolated H2 MySQL-mode database using the exact Flyway migrations (`V1` + `V2`) and verify authentication, role/apartment isolation, prediction edge cases, Haversine allocation, concurrent booking locks, shared order cost splitting, and the end-to-end OTP delivery workflow.

## Production Deployment Guide
- **Frontend**: Deploy `frontend/dist` (`npm run build`) to Vercel, Netlify, or Nginx with `VITE_API_BASE_URL` and `VITE_WS_URL` pointing to your HTTPS backend domain.
- **Backend**: Build the executable JAR (`mvn clean package -DskipTests`) or container image (`backend/Dockerfile`) and deploy to AWS ECS/EC2, Render, or Railway with `SPRING_PROFILES_ACTIVE=prod`, `COOKIE_SECURE=true`, strong 256-bit `JWT_SECRET`, and `CORS_ALLOWED_ORIGINS` set to your frontend origin.
- **Database**: Use Amazon RDS for MySQL 8.0 or Managed MySQL with TLS enabled (`useSSL=true`) and automated daily backups. Flyway runs migrations automatically on startup.
