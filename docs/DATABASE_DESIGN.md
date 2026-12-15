# Database Design & ER Diagram — Travel Agency Management System (TAMS)

**Version:** 1.0 (Approved)  
**Date:** 2026-12-14  
**Database Engine:** PostgreSQL  
**ORM:** Hibernate / Spring Data JPA

---

## 1. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    users {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR phone
        VARCHAR role
        BOOLEAN is_active
        TIMESTAMPTZ deleted_at
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    destinations {
        BIGINT id PK
        VARCHAR name
        VARCHAR region
        VARCHAR country
        TEXT description
        NUMERIC latitude
        NUMERIC longitude
        BOOLEAN is_active
        TIMESTAMPTZ deleted_at
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    tour_packages {
        BIGINT id PK
        VARCHAR title
        TEXT description
        INTEGER duration_days
        NUMERIC base_price_mmk
        BOOLEAN is_active
        TIMESTAMPTZ deleted_at
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    tour_package_destinations {
        BIGINT tour_package_id PK,FK
        BIGINT destination_id PK,FK
    }

    tour_schedules {
        BIGINT id PK
        BIGINT tour_package_id FK
        DATE departure_date
        DATE return_date
        INTEGER total_capacity
        INTEGER available_seats
        VARCHAR status
        BIGINT version
        BOOLEAN is_active
        TIMESTAMPTZ deleted_at
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    bookings {
        BIGINT id PK
        VARCHAR booking_reference UK
        BIGINT user_id FK
        BIGINT tour_schedule_id FK
        INTEGER number_of_travelers
        NUMERIC total_amount_mmk
        VARCHAR status
        TEXT special_requests
        BIGINT reviewed_by FK
        TIMESTAMPTZ reviewed_at
        VARCHAR rejection_reason
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    payments {
        BIGINT id PK
        BIGINT booking_id FK,UK
        NUMERIC amount_mmk
        VARCHAR currency
        VARCHAR payment_method
        VARCHAR status
        VARCHAR transaction_reference
        TIMESTAMPTZ paid_at
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    reviews {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT tour_package_id FK
        INTEGER rating
        TEXT comment
        BOOLEAN is_active
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    destinations ||--o{ tour_package_destinations : "featured_in"
    tour_packages ||--o{ tour_package_destinations : "visits"
    tour_packages ||--o{ tour_schedules : "has_departures"
    tour_packages ||--o{ reviews : "receives"
    users ||--o{ bookings : "submits"
    users ||--o{ bookings : "reviews_as_admin"
    users ||--o{ reviews : "writes"
    tour_schedules ||--o{ bookings : "booked_for"
    bookings ||--o| payments : "generates_on_approval"
```

---

## 2. Table Definitions & Constraints

### `users`
* **Purpose:** Stores customer and admin accounts.
* **Key Columns:** `id` (`BIGSERIAL` PK), `full_name` (`VARCHAR(100)`), `email` (`VARCHAR(150)` `UNIQUE NOT NULL`), `password_hash` (`VARCHAR(255)` `NOT NULL`), `phone` (`VARCHAR(30)`), `role` (`VARCHAR(20)` `NOT NULL`: `CUSTOMER`, `ADMIN`), `is_active` (`BOOLEAN` default `true`), `deleted_at` (`TIMESTAMPTZ`), `created_at`, `updated_at`.

### `destinations`
* **Purpose:** Stores travel destinations and GPS coordinates for distance calculation.
* **Key Columns:** `id` PK, `name` (`VARCHAR(150)` `NOT NULL`), `region` (`VARCHAR(100)`), `country` (`VARCHAR(100)` `NOT NULL`), `description` (`TEXT` `NOT NULL`), `latitude` (`NUMERIC(9,6)` `NOT NULL`), `longitude` (`NUMERIC(9,6)` `NOT NULL`), `is_active`, `deleted_at`, `created_at`, `updated_at`.

### `tour_packages`
* **Purpose:** Reusable tour product templates.
* **Key Columns:** `id` PK, `title` (`VARCHAR(150)` `NOT NULL`), `description` (`TEXT` `NOT NULL`), `duration_days` (`INTEGER` `CHECK (duration_days > 0)`), `base_price_mmk` (`NUMERIC(12,2)` `CHECK (base_price_mmk >= 0)`), `is_active`, `deleted_at`, `created_at`, `updated_at`.

### `tour_package_destinations` (Join Table)
* **Purpose:** Links `tour_packages` and `destinations` in a **Many-to-Many** relationship.
* **Key Columns:** `tour_package_id` (FK -> `tour_packages.id`), `destination_id` (FK -> `destinations.id`), composite PK `(tour_package_id, destination_id)`.

### `tour_schedules`
* **Purpose:** Concrete scheduled departures for a `TourPackage` with seat availability.
* **Key Columns:** `id` PK, `tour_package_id` (FK -> `tour_packages.id`), `departure_date` (`DATE`), `return_date` (`DATE`), `total_capacity` (`INTEGER`), `available_seats` (`INTEGER`), `status` (`VARCHAR(20)`: `OPEN`, `FULL`, `CANCELLED`), `version` (`BIGINT` for `@Version` optimistic locking), `is_active`, `deleted_at`, `created_at`, `updated_at`.
* **Check Constraints:** `return_date >= departure_date`, `total_capacity > 0`, `available_seats >= 0 AND available_seats <= total_capacity`.

### `bookings`
* **Purpose:** Tracks customer booking requests, approval decisions, and price snapshots.
* **Key Columns:** `id` PK, `booking_reference` (`VARCHAR(30)` `UNIQUE NOT NULL`), `user_id` (FK -> `users.id`), `tour_schedule_id` (FK -> `tour_schedules.id`), `number_of_travelers` (`INTEGER` `CHECK > 0`), `total_amount_mmk` (`NUMERIC(12,2)` `NOT NULL` — price snapshot at booking time), `status` (`VARCHAR(20)`: `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`), `special_requests` (`TEXT`), `reviewed_by` (FK -> `users.id`, nullable), `reviewed_at` (`TIMESTAMPTZ`), `rejection_reason` (`VARCHAR(255)`), `created_at`, `updated_at`.

### `payments`
* **Purpose:** Tracks offline/manual payment records (`1-to-1` with approved `bookings`) in `MMK`.
* **Key Columns:** `id` PK, `booking_id` (FK -> `bookings.id`, `UNIQUE NOT NULL`), `amount_mmk` (`NUMERIC(12,2)` `NOT NULL`), `currency` (`VARCHAR(10)` default `'MMK'`), `payment_method` (`VARCHAR(30)`: `CASH`, `BANK_TRANSFER`, `MOBILE_PAY`), `status` (`VARCHAR(20)`: `PENDING`, `PAID`, `FAILED`, `REFUNDED`), `transaction_reference` (`VARCHAR(100)`), `paid_at` (`TIMESTAMPTZ`), `created_at`, `updated_at`.

### `reviews`
* **Purpose:** Customer ratings and comments per `TourPackage`.
* **Key Columns:** `id` PK, `user_id` (FK -> `users.id`), `tour_package_id` (FK -> `tour_packages.id`), `rating` (`INTEGER` `CHECK (rating BETWEEN 1 AND 5)`), `comment` (`TEXT`), `is_active` (`BOOLEAN` default `true`), `created_at`, `updated_at`.
* **Constraints:** `UNIQUE (user_id, tour_package_id)` — enforces 1 review per customer per package.

---

## 3. Indexing & Concurrency Strategy

* **Explicit Foreign Key Indexes** (PostgreSQL does not auto-index FKs):
  * `tour_package_destinations(destination_id)`
  * `tour_schedules(tour_package_id)`
  * `bookings(user_id)`, `bookings(tour_schedule_id)`
  * `reviews(tour_package_id)`
* **Query & Filter Indexes:**
  * `tour_packages(is_active, base_price_mmk)`
  * `tour_schedules(departure_date, status, available_seats)`
  * `bookings(status, created_at)`
  * `payments(status)`
* **Concurrency Control:** Seat deduction on Admin approval executes inside `@Transactional` using pessimistic/optimistic locking on `tour_schedules` so concurrent approvals cannot reduce `available_seats` below `0`.
