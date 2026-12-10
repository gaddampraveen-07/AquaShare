# AquaShare – System Architecture

## 1. Architectural Overview
AquaShare is built as a **clean, layered modular monolith** using Java 21 + Spring Boot 3.3, MySQL 8.0 with Flyway migrations, and a React 18 (JavaScript ES6+) + Vite SPA frontend.

```mermaid
flowchart TB
    subgraph Clients["Client Layer (React 18 + Vite)"]
        UI_PUB["Public Portal (Landing, Auth, Reset)"]
        UI_MGR["Apartment Manager Dashboard"]
        UI_RES["Resident Portal"]
        UI_SUP["Tanker Supplier Console"]
        UI_DRV["Driver Mobile-Friendly Console"]
        UI_ADM["Administrator Console"]
    end

    subgraph Transport["API & Real-Time Gateway"]
        REST["REST API (Spring MVC + OpenAPI / Swagger)"]
        WS["STOMP over WebSocket (/ws)"]
        SEC["Spring Security Filter Chain (JWT + HttpOnly Refresh Cookie + Rate Limiter)"]
    end

    subgraph Core["Spring Boot Modular Monolith (com.aquashare)"]
        AUTH["Auth & Identity Module"]
        APT["Apartment & Water Tank Module"]
        PRED["Shortage Prediction Engine (WMA + Scheduler)"]
        ALLOC["Smart Allocation Engine (Haversine + Weighted Score)"]
        PRIO["Emergency Priority Engine (PriorityQueue + DB Persistence)"]
        BOOK["Booking & Shared Order Module"]
        DELIV["Delivery Tracking & OTP Verification"]
        FIN["Expense, Payment (Razorpay-ready) & Analytics"]
        NOTIF["Notification & Audit Module"]
    end

    subgraph Data["Persistence Layer"]
        MYSQL[("MySQL 8.0 (30 Normalized Tables + Flyway)")]
    end

    Clients -->|HTTPS / JSON + Bearer JWT| SEC
    Clients -->|STOMP / WSS| SEC
    SEC --> REST
    SEC --> WS
    REST --> Core
    WS --> NOTIF
    Core --> MYSQL
```

## 2. Security Architecture
- **Stateless Access JWT** (15 min TTL) sent via `Authorization: Bearer <token>` and held in React memory/context (never persisted in `localStorage` for sensitive refresh state).
- **HttpOnly, SameSite=Lax/Strict Refresh Token Cookie** backed by `refresh_tokens` table in MySQL with token rotation and revocation on logout.
- **Role-Based Access Control (RBAC)** across 5 roles: `APARTMENT_MANAGER`, `RESIDENT`, `TANKER_SUPPLIER`, `DRIVER`, `ADMIN`.
- **Resource Ownership & Tenant Isolation**: Managers and residents can only access their assigned apartment(s); suppliers only access their own tankers, drivers, and bookings; drivers only access deliveries assigned to them.
- **Rate Limiting**: In-memory sliding-window rate limiter on `/api/auth/**` and `/api/deliveries/*/verify-otp`.
- **WebSocket STOMP Authentication**: JWT validated on STOMP `CONNECT` frame via `ChannelInterceptor`, enforcing `/user/queue/notifications` per-user isolation.

## 3. Core Algorithms
1. **Water Shortage Prediction (`WaterPredictionService`)**:
   - Computes weighted moving average (WMA) of recent hourly consumption records (higher weight on recent intervals).
   - Falls back to configurable default per-resident consumption (`default_consumption_per_resident_lph`) when historical records are insufficient.
   - Prevents division-by-zero when consumption is zero.
   - Classifies risk: `NORMAL` (>24h), `LOW` (12–24h), `HIGH` (4–12h), `CRITICAL` (<=4h), using admin-configurable `system_settings`.
   - Scheduled every 15 minutes (`Asia/Kolkata`) with deduplicated risk-transition notifications.
2. **Smart Tanker Allocation (`TankerAllocationService`)**:
   - Uses Haversine distance between apartment and supplier coordinates.
   - Filters active/approved suppliers, non-maintenance available tankers meeting capacity, and conflict-free booking windows.
   - Normalizes and scores candidates using configurable weights (Delivery Time 30%, Distance 25%, Price 20%, Rating 15%, Capacity Suitability 10%).
   - Uses pessimistic database locking (`PESSIMISTIC_WRITE`) during booking creation to prevent double-booking a tanker.
3. **Emergency Prioritization (`EmergencyPriorityService`)**:
   - Scores pending bookings 0–100 across Shortage Severity (40%), Remaining Time (30%), Affected Residents (20%), and Waiting Time (10%), with an anti-starvation age boost so normal requests are never permanently starved and duplicate-spam protection per apartment.
   - Ranks pending queue via Java `PriorityQueue` and persists scores in MySQL every 5 minutes.
4. **Shared Tanker Ordering (`SharedOrderService`)**:
   - Aggregates nearby apartment water requirements into optimal tanker capacity tiers (2k–20k L).
   - Distributes cost via `BigDecimal` (`RoundingMode.HALF_UP`) proportional to requested litres, assigning any 1-paise/rupee rounding remainder deterministically to the last/initiator participant so totals reconcile exactly.
