# Project Requirement Specification (PRS) — Travel Agency Management System (TAMS)

**Version:** 1.0 (Approved)  
**Date:** 2026-12-14  
**Architecture Style:** Modular Monolith (Layered Spring Boot REST API)  
**Default Currency:** `MMK` (stored via `BigDecimal`)

---

## 1. Purpose and Scope

### Purpose
* **Business Objective:** Provide a RESTful backend for a local travel agency enabling customers to discover destinations and tour packages, calculate road distance/travel time from their starting location, submit and track bookings, view payment records, and post reviews—while administrators manage inventory, schedules, bookings, users, and operational reports.
* **Engineering Objective:** Serve as a Junior Java Backend Developer portfolio project demonstrating clean layered architecture, relational database modeling, Spring Security + JWT authentication, external API integration, automated testing, and Dockerized deployment.

### In Scope (Core Backend — Phases 2–15)
* Stateless JWT Authentication & Role-Based Access Control (`ROLE_CUSTOMER`, `ROLE_ADMIN`)
* User profile management and Admin user administration
* Destination management with geographic coordinates (`latitude`, `longitude`)
* Tour Package templates & Tour Schedule departure management with search, filtering, sorting, and pagination
* Booking request, cancellation (`PENDING` only), and Admin approval/rejection workflows
* Payment record and status tracking in `MMK` (no live payment gateway integration)
* Customer reviews and ratings
* Road distance and estimated travel time calculation via a free-tier open routing service
* Admin booking and revenue reporting

### Out of Scope
* Frontend client application
* Real payment gateway integration (Stripe/PayPal webhooks, online checkout)
* Microservices, distributed caching, or message queues
* **Deferred to Phase 16:** Database-grounded Tour Assistant (only after core backend completion)

---

## 2. Proposed Technology Stack

* **Language & Runtime:** Java 21
* **Framework:** Spring Boot (Spring Web, Spring Data JPA / Hibernate, Spring Security, Bean Validation)
* **Database:** PostgreSQL
* **Authentication:** JWT + BCrypt password hashing
* **Build Tool:** Maven
* **API Documentation:** OpenAPI / Swagger
* **Testing:** JUnit 5, Mockito, Spring Boot Test
* **DevOps & Collaboration:** Docker, Git, GitHub

---

## 3. System Actors

| Actor | Description |
| :--- | :--- |
| **Guest** | Unauthenticated visitor browsing public destinations, tour packages, schedules, and reviews, or calculating travel distance. |
| **Customer (`ROLE_CUSTOMER`)** | Authenticated traveler managing their profile, submitting/cancelling (`PENDING`) bookings, viewing payment records, and writing/managing own reviews. |
| **Admin (`ROLE_ADMIN`)** | Agency staff managing destinations, tour packages, schedules, users, booking approvals/rejections, payment statuses, review moderation, and reports. |

---

## 4. Functional Requirements

| ID | Module | Requirement |
| :--- | :--- | :--- |
| **FR-1** | **Auth** | Customers can register and log in to receive a signed JWT; passwords are hashed before storage. |
| **FR-2** | **Auth** | Endpoints enforce role-based access control (`CUSTOMER`, `ADMIN`) and resource ownership checks. |
| **FR-3** | **Users** | Customers can view and update their profile; Admins can list, view, and manage user accounts (soft delete / activation). |
| **FR-4** | **Destinations** | Public read/search of active destinations (including coordinates); Admin create, update, and soft delete. |
| **FR-5** | **Tour Packages & Schedules** | Public browse, search, filter, sort, and pagination of packages and departure schedules; Admin CRUD and availability management. |
| **FR-6** | **Bookings** | Customers submit booking requests for a specific `TourSchedule`, view their bookings, and cancel `PENDING` bookings. Admins view all bookings and approve/reject `PENDING` bookings. |
| **FR-7** | **Payments** | System automatically creates a `PENDING` payment record (in `MMK`) when a booking is approved; Admins update payment status (`PAID`, `FAILED`, `REFUNDED`). |
| **FR-8** | **Reviews** | Any authenticated customer can submit a rating and review for a `TourPackage` (1 review per customer per package), edit/delete their own review; Admins can moderate/remove reviews. |
| **FR-9** | **Location & Distance** | Given customer starting coordinates `(lat, lon)` and a destination's coordinates, compute road distance and estimated travel time via a free-tier open routing service. |
| **FR-10** | **Admin Reporting** | Admins can view basic booking counts by status and revenue reports in `MMK`. |
| **FR-11** | **Tour Assistant (Phase 16)** | Post-core assistant answers queries strictly from live PostgreSQL records without inventing prices, schedules, or availability. |

---

## 5. Non-Functional Requirements

* **Security:** Stateless JWT auth; BCrypt password hashing; environment-variable secret management (`JWT_SECRET`, DB credentials, routing API key).
* **Data Integrity & Concurrency:** PostgreSQL foreign keys and `@Transactional` boundaries around booking approval and seat deduction to prevent overbooking under concurrent requests.
* **Validation & Error Handling:** `jakarta.validation` on DTOs and consistent JSON error payloads via `@RestControllerAdvice`.
* **API Documentation:** Interactive OpenAPI/Swagger specification.
* **Resilience:** External routing service calls use timeouts, input validation, and graceful fallback/error handling for free-tier rate limits or outages.
* **Testability & Maintainability:** Strict DTO ↔ Entity separation; unit tests (JUnit 5 + Mockito) and integration tests (`@SpringBootTest`).
* **Portability:** Containerized with Docker / Docker Compose.

---

## 6. Approved Domain Rules & Architectural Decisions

1. **Schedule Model (Option B):** `TourPackage` is the reusable tour template (title, description, destination, duration, base price in `MMK`). `TourSchedule` represents concrete departure dates with `totalCapacity` and `availableSeats`.
2. **Seat Deduction Timing:** Seats are **not** deducted when a customer submits a `PENDING` booking. Seats are checked and deducted **only when an Admin approves** the booking inside a transaction (`availableSeats >= numberOfTravelers`).
3. **Cancellation Rule:** Customers may cancel **only `PENDING` bookings**.
4. **Payment Lifecycle & Currency:** A `PENDING` payment record in **`MMK`** (`BigDecimal`) is automatically generated when a booking is approved. No live payment gateway is used in core phases.
5. **Review Eligibility:** Any authenticated customer may review a `TourPackage` (1 review per customer per package).
6. **Routing Service:** Use a free-tier open routing service (e.g., OpenRouteService) behind a `DistanceService` interface for loose coupling and testability.
7. **Deletion Policy:** Soft deletes (`isActive = false` / `deletedAt`) for `User`, `Destination`, `TourPackage`, and `TourSchedule` to preserve historical booking, payment, and reporting integrity.

---

## 7. Project Progress Checklist

- [x] **Phase 1:** Requirements Engineering and PRS (`docs/PRS.md` approved)
- [x] **Phase 2:** Use Case Diagram and System Architecture (`docs/ARCHITECTURE.md` approved)
- [x] **Phase 3:** ER Diagram and Database Design (`docs/DATABASE_DESIGN.md` approved)
- [x] **Phase 4:** API Design and Endpoint Documentation (`docs/API_SPEC.md` approved)
- [ ] **Phase 5:** Spring Boot Project Initialization & Git Setup
- [ ] **Phase 6:** Database Configuration and JPA
- [ ] **Phase 7:** Destination and Tour Package Modules
- [ ] **Phase 8:** Authentication and Authorization
- [ ] **Phase 9:** Booking Management
- [ ] **Phase 10:** Payment Records and Reviews
- [ ] **Phase 11:** Validation and Exception Handling
- [ ] **Phase 12:** Location and Distance Services
- [ ] **Phase 13:** Admin and Reporting Features
- [ ] **Phase 14:** Unit and Integration Testing
- [ ] **Phase 15:** Docker, Deployment, and GitHub Documentation
- [ ] **Phase 16:** Optional Tour Assistant
