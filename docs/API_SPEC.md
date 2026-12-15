# API Specification — Travel Agency Management System (TAMS)

**Version:** 1.0 (Approved)  
**Date:** 2026-12-14  
**Base Path:** `/api/v1`  
**Currency:** `MMK`

---

## 1. API Conventions

### Standard Pagination Wrapper (`PageResponse<T>`)
Paginated list endpoints accept `?page=0&size=10&sort=field,asc|desc` and return:
```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "last": true
}
```

### Standard Error Response (`ErrorResponse`)
```json
{
  "timestamp": "2026-12-14T14:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/bookings",
  "fieldErrors": {
    "numberOfTravelers": "must be greater than 0"
  }
}
```

### HTTP Status Codes
* `200 OK` — Successful read/update
* `201 Created` — Resource created
* `204 No Content` — Soft delete completed with no response body
* `400 Bad Request` — Validation failure or malformed input
* `401 Unauthorized` — Missing, expired, or invalid JWT
* `403 Forbidden` — Insufficient role or non-owner access
* `404 Not Found` — Resource does not exist or is soft-deleted
* `409 Conflict` — State/uniqueness conflict (duplicate email/review, insufficient seats, invalid status transition)
* `503 Service Unavailable` — External routing service timeout or rate limit

---

## 2. Endpoint Inventory

### A. Authentication (`/api/v1/auth`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Register a new `CUSTOMER` account |
| `POST` | `/api/v1/auth/login` | Public | Authenticate credentials and return JWT + user summary |

### B. Users (`/api/v1/users` & `/api/v1/admin/users`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/users/me` | Customer / Admin | Get own profile |
| `PUT` | `/api/v1/users/me` | Customer / Admin | Update own profile (`fullName`, `phone`) |
| `PATCH` | `/api/v1/users/me/password` | Customer / Admin | Change own password |
| `GET` | `/api/v1/admin/users` | Admin | List/search users (paginated) |
| `GET` | `/api/v1/admin/users/{id}` | Admin | Get user details |
| `PATCH` | `/api/v1/admin/users/{id}/status` | Admin | Activate or soft-delete (`isActive`) user |

### C. Destinations (`/api/v1/destinations`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/destinations` | Public | List/search active destinations (`?keyword=&country=&page=&size=&sort=`) |
| `GET` | `/api/v1/destinations/{id}` | Public | Get destination details including coordinates |
| `POST` | `/api/v1/destinations` | Admin | Create destination |
| `PUT` | `/api/v1/destinations/{id}` | Admin | Update destination |
| `DELETE` | `/api/v1/destinations/{id}` | Admin | Soft delete destination |

### D. Tour Packages & Schedules (`/api/v1/tour-packages`, `/api/v1/tour-schedules`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/tour-packages` | Public | Search, filter (`destinationId`, `minPrice`, `maxPrice`, `minDuration`, `maxDuration`, `hasAvailableSeats`), sort, paginate |
| `GET` | `/api/v1/tour-packages/{id}` | Public | Package details (linked destinations, avg rating, upcoming schedules) |
| `POST` | `/api/v1/tour-packages` | Admin | Create package template (`destinationIds` list) |
| `PUT` | `/api/v1/tour-packages/{id}` | Admin | Update package template and linked destinations |
| `DELETE` | `/api/v1/tour-packages/{id}` | Admin | Soft delete package |
| `GET` | `/api/v1/tour-packages/{packageId}/schedules` | Public | List active departure schedules for a package |
| `POST` | `/api/v1/tour-packages/{packageId}/schedules` | Admin | Add departure schedule |
| `PUT` | `/api/v1/tour-schedules/{scheduleId}` | Admin | Update schedule dates/capacity/status |
| `DELETE` | `/api/v1/tour-schedules/{scheduleId}` | Admin | Soft delete schedule |

### E. Bookings (`/api/v1/bookings` & `/api/v1/admin/bookings`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/bookings` | Customer | Submit `PENDING` booking request (`tourScheduleId`, `numberOfTravelers`, `specialRequests`) |
| `GET` | `/api/v1/bookings/my` | Customer | View own bookings (paginated, optional `?status=`) |
| `GET` | `/api/v1/bookings/{id}` | Owner or Admin | View single booking details |
| `PATCH` | `/api/v1/bookings/{id}/cancel` | Owner (Customer) | Cancel own `PENDING` booking |
| `GET` | `/api/v1/admin/bookings` | Admin | List all bookings (`?status=&scheduleId=`, paginated) |
| `PATCH` | `/api/v1/admin/bookings/{id}/approve` | Admin | Approve `PENDING` booking, deduct seats, auto-create `PENDING` `MMK` payment |
| `PATCH` | `/api/v1/admin/bookings/{id}/reject` | Admin | Reject `PENDING` booking (optional `rejectionReason`) |

### F. Payments (`/api/v1/payments` & `/api/v1/admin/payments`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/payments/booking/{bookingId}` | Owner or Admin | View payment record for a booking |
| `GET` | `/api/v1/admin/payments` | Admin | List payment records (`?status=`, paginated) |
| `PATCH` | `/api/v1/admin/payments/{id}/status` | Admin | Update payment status (`PAID`, `FAILED`, `REFUNDED`), `paymentMethod`, `transactionReference` |

### G. Reviews (`/api/v1/tour-packages/{packageId}/reviews`, `/api/v1/reviews`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/tour-packages/{packageId}/reviews` | Public | List active reviews for a package (paginated) |
| `POST` | `/api/v1/tour-packages/{packageId}/reviews` | Customer | Submit rating (1–5) and comment (1 per customer per package) |
| `PUT` | `/api/v1/reviews/{id}` | Owner (Customer) | Update own review |
| `DELETE` | `/api/v1/reviews/{id}` | Owner or Admin | Delete/hide review |

### H. Location & Distance (`/api/v1/locations`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/locations/distance` | Public | Query `?destinationId=&originLat=&originLon=` → road distance (km) and estimated travel time |

### I. Admin Reporting (`/api/v1/admin/reports`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/admin/reports/bookings-summary` | Admin | Booking counts grouped by status |
| `GET` | `/api/v1/admin/reports/revenue` | Admin | Total `MMK` revenue from `PAID` payments (optional `?from=&to=`) |
