# Movie Ticket Booking System

A Spring Boot 3 monolithic REST API for movie ticket booking with seat-level optimistic concurrency control, time-bound holds, dynamic pricing, discount codes, refund policies, and role-based access control.

## Tech Stack

- Java 17
- Spring Boot 3.2 (Web, Data JPA, Security, Validation)
- H2 in-memory database
- JUnit 5, Mockito

## Assumptions

- **Payment is simulated** — no external payment gateway; successful confirmation records a `SUCCESS` payment.
- **Single Auditorium within a single Theater** each theater is assumed to have a single room.
- **Single monolith, single H2 database** — no distributed locks or microservices. Incase of multiple shards we could have sharded StoredSeat and StoredShowSeat on theaterId allowing same concurrency control
- **Hold duration** defaults to 10 minutes; scheduler sweeps every 30 seconds.
- **Multi-seat holds are all-or-nothing** — if any seat fails OCC, the transaction rolls back.
- **Weekend pricing** applies when the show starts on Saturday or Sunday.
- **Reminders** are sent (simulated via logs) for confirmed bookings with shows starting within 24 hours.
- **Authentication** uses HTTP Basic Auth (no JWT/OAuth).
- **No UI, deployment, or CI/CD** per assignment scope.

## Seed Users

| Username | Password | Role     |
|----------|----------|----------|
| admin    | admin    | ADMIN    |
| customer | customer | CUSTOMER |

## Running the Application

```bash
mvn spring-boot:run
```

H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:moviedb`)

## Running Tests

```bash
mvn test
```

## API Overview

### Admin (`/api/admin/**`) — requires `ADMIN` role

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/cities` | Create city |
| GET    | `/cities` | List cities |
| POST   | `/theaters` | Create theater |
| GET    | `/cities/{cityId}/theaters` | List theaters in city |
| POST   | `/shows` | Create show (auto-initializes show seats from theater layout) |
| POST   | `/theaters/{id}/seat-layouts` | Create seat layout |
| POST   | `/theaters/{id}/pricing-tiers` | Configure tier pricing |
| POST   | `/refund-policies` | Create refund policy |
| POST   | `/discount-codes` | Create discount code |

### Customer (`/api/shows/**`, `/api/bookings/**`) — requires `CUSTOMER` role

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET    | `/api/shows?cityId=&date=` | Browse shows |
| GET    | `/api/shows/{id}/seats` | Seat map with availability |
| POST   | `/api/bookings/hold` | Hold seats (`{ showId, showSeatIds }`) |
| POST   | `/api/bookings/{id}/confirm` | Confirm booking with payment |
| POST   | `/api/bookings/{id}/cancel` | Cancel and apply refund policy |
| GET    | `/api/bookings/me` | Booking history |
| GET    | `/api/bookings/{id}` | Booking details |

## Concurrency Model

`ShowSeat` uses JPA `@Version` for optimistic locking. Concurrent hold attempts on the same seat result in `409 Conflict` (`seat_unavailable`). A scheduled task releases expired holds automatically.

## Architecture
Layered design: **Controller → Service → Repository**. DTOs isolate API contracts from JPA entities, services use domain models and repositories use domain entities. 
Booking confirmation publishes async `BookingConfirmedEvent` for non-blocking notifications.

## Configurable Refund Policies
Refund policies are stored in a single table using discriminator column 'refund_type' 
Refund strategy is applied based on refund type and the refund type with highest refund is selected.
