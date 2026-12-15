# System Architecture & Use Cases — Travel Agency Management System (TAMS)

**Version:** 1.0 (Approved)  
**Date:** 2026-12-14  
**Architecture Style:** Layered Modular Monolith (Top-Level Package-by-Layer)

---

## 1. Use Case Overview

### Actors
* **Guest:** Unauthenticated user browsing destinations, tour packages, schedules, reviews, and calculating travel distance.
* **Customer (`ROLE_CUSTOMER`):** Authenticated user with Guest capabilities plus profile management, booking submission, cancelling `PENDING` bookings, viewing payment records, and managing own reviews.
* **Admin (`ROLE_ADMIN`):** Manages users, destinations, tour packages/schedules, approves/rejects bookings, updates payment statuses, moderates reviews, and views reports.

```mermaid
flowchart LR
    Guest["Guest (Unauthenticated)"]
    Customer["Customer (ROLE_CUSTOMER)"]
    Admin["Admin (ROLE_ADMIN)"]

    subgraph Public["Public Discovery & Auth"]
        UC1["Register / Login"]
        UC2["Browse & Search Destinations"]
        UC3["Browse, Filter, Sort Tour Packages & Schedules"]
        UC4["View Package Reviews"]
        UC5["Calculate Road Distance & Travel Time"]
    end

    subgraph CustomerFlow["Customer Operations"]
        UC6["Manage Own Profile"]
        UC7["Submit Booking Request"]
        UC8["View Own Bookings & Payments"]
        UC9["Cancel PENDING Booking"]
        UC10["Create / Edit / Delete Own Review"]
    end

    subgraph AdminFlow["Admin Operations"]
        UC11["Manage Users (View / Soft Delete)"]
        UC12["CRUD Destinations & Tour Packages/Schedules"]
        UC13["Approve / Reject PENDING Bookings"]
        UC14["Update Payment Status (MMK)"]
        UC15["Moderate Reviews"]
        UC16["View Booking & Revenue Reports"]
    end

    Guest --> UC1
    Guest --> UC2
    Guest --> UC3
    Guest --> UC4
    Guest --> UC5

    Customer --> Guest
    Customer --> UC6
    Customer --> UC7
    Customer --> UC8
    Customer --> UC9
    Customer --> UC10

    Admin --> UC11
    Admin --> UC12
    Admin --> UC13
    Admin --> UC14
    Admin --> UC15
    Admin --> UC16
```

---

## 2. Layered System Architecture

```mermaid
flowchart TD
    Client["HTTP Client (Swagger / Postman / Frontend)"] --> SecFilter["Security Layer (JwtAuthenticationFilter + SecurityFilterChain)"]
    SecFilter --> Controller["Controller Layer (@RestController + @Valid DTOs)"]
    Controller --> Service["Service Layer (@Service + @Transactional Business Logic)"]
    Controller -. "Exceptions" .-> ExHandler["Exception Handling Layer (@RestControllerAdvice)"]
    Service -. "Domain Exceptions" .-> ExHandler
    Service --> Repo["Repository Layer (Spring Data JPA Interfaces)"]
    Service --> ExtClient["External Integration (DistanceService -> OpenRouteService)"]
    Repo --> Entity["Entity Layer (@Entity / Hibernate ORM)"]
    Entity --> DB[("PostgreSQL Database")]
```

---

## 3. Package Structure (Top-Level Package-by-Layer)

```text
com.tams
├── controller       # REST endpoints (@RestController)
├── service          # Business logic interfaces (and service.impl for @Service / @Transactional implementations)
├── repository       # Spring Data JPA repositories (JpaRepository)
├── entity           # JPA entities (@Entity) and domain enums
├── dto              # Request/Response DTOs grouped by domain (auth, user, destination, tourpackage, booking, payment, review, location, report)
├── config           # OpenAPI/Swagger, RestClient, auditing/CORS configuration
├── security         # SecurityConfig, JwtService, JwtAuthenticationFilter, CustomUserDetailsService
└── exception        # GlobalExceptionHandler (@RestControllerAdvice), custom exceptions, ErrorResponse
```

---

## 4. Layer Responsibilities & Architectural Boundaries

1. **Controller Layer:** HTTP boundary only. Accepts validated Request DTOs (`@Valid`), invokes Service methods, and returns `ResponseEntity` wrapping Response DTOs. Never accesses Repositories directly or returns Entities.
2. **Service Layer:** Owns business rules, authorization ownership checks, and `@Transactional` boundaries (e.g., atomic seat deduction + payment creation upon booking approval). Cross-domain collaboration goes through **Service-to-Service** calls (e.g., `BookingService` calls `PaymentService`), not by injecting another domain's Repository directly.
3. **Repository Layer:** Spring Data JPA interfaces handling persistence and query methods against PostgreSQL.
4. **Entity Layer:** Database table mappings via Hibernate/JPA. Kept strictly internal to Service/Repository layers.
5. **DTO Layer:** Immutable Java `record`s (or classes) defining clean API request/response contracts, preventing accidental data leakage and Hibernate serialization issues.
6. **Security Layer:** Stateless JWT authentication filter executed before Controllers, plus method/URL-level role enforcement (`ROLE_CUSTOMER`, `ROLE_ADMIN`).
7. **Exception Handling Layer:** Centralized `@RestControllerAdvice` translating validation errors and domain exceptions into consistent JSON error responses.
8. **Configuration & External Integrations:** `DistanceService` interface decouples business code from the third-party routing provider (OpenRouteService) for easy testing and resilience.
