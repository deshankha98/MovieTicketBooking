Act as an Expert Staff Software Engineer. We are building a monolithic RESTful Spring Boot application for a high-scale Movie Ticket Booking System. Do not generate any UI or frontend components; focus strictly on the backend APIs. The goal is to build a robust, production-ready foundation with clean database interactions, strict concurrency control, and comprehensive testing.
Tech Stack Requirements
Language: Java (17 or 17+)
Build Tool: Maven
Framework: Spring Boot 3.x (Web, Data JPA, Security, Validation)
Database: H2 In-Memory SQL Database (configure for application startup and testing)
Testing: JUnit 5, Mockito

Core Domain Entities
Design the JPA entities to model the following cleanly:
User (with roles: ADMIN, CUSTOMER)
City, Theater, Show
SeatLayout, Seat
Booking, Payment, DiscountCode, RefundPolicy

Seat Entity Specifics & Optimistic Locking
The Seat entity (or a specific SeatInstance tied to a Show) must contain the following fields to manage state:

heldBy: A reference to the user currently holding the seat.

expiredBy: A timestamp (LocalDateTime) indicating when the hold expires.

version: A @Version annotated field to enforce Optimistic Concurrency Control (OCC).

Critical Business Logic & Edge Cases

Concurrency Control (OCC): To avoid deadlocks when users book multiple seats simultaneously, do not use database-level pessimistic locks. Rely on the @Version field. When a user attempts to select seats, update the status to HELD, set heldBy, and set expiredBy. If another thread modifies the seat first, Spring Data JPA will throw an ObjectOptimisticLockingFailureException. Catch this exception in a @RestControllerAdvice and return a clean HTTP 409 Conflict instructing the user that the seat is no longer available.

Time-Bound Holds: Implement a scheduled task (@Scheduled) to periodically sweep the database for seats where the expiredBy timestamp has passed and the state is still HELD. Revert these seats to an AVAILABLE state and clear the heldBy and expiredBy fields.

Pricing Engine: Implement a service that calculates the final price dynamically based on base price, seat tier markups, temporal adjustments, and active discount codes.

Refund Engine: Implement a service that implements visitor pattern based on Refund Type to figure out all possible refunds and apply the highest refund. Refund entity will be stored in a Single table and discriminator column from Base class would be 'refund_type'.

Async Notifications: Implement Spring Application Events (@Async) to decouple the notification system. The booking flow must publish an event upon success, allowing a separate listener to simulate sending confirmation emails without blocking the HTTP response.

Security & RBAC: Do NOT use JWT or token-based authentication. Implement Spring Security using HTTP Basic Authentication. Create a custom UserDetailsService that fetches the user and their role (ADMIN or CUSTOMER) directly from the H2 database to populate the GrantedAuthorities. Secure the endpoints using @PreAuthorize annotations.

Execution Plan
Please generate the code incrementally in the following phases. Wait for my approval between each phase.

Bootstrap & Config: Provide the pom.xml dependencies and application.yml setup for the H2 database and Spring JPA.

Data Model: Generate the JPA Entities and Repositories, ensuring the @Version annotation is correctly applied for OCC.

Service Layer (Core): Generate the Booking Service, explicitly detailing the transactional boundaries and the seat selection logic handling the HELD state transitions.

API Layer & Exception Handling: Generate the REST Controllers and the RestControllerAdvice to map the ObjectOptimisticLockingFailureException to a user-friendly API response.

Testing: Generate JUnit 5 tests specifically for the concurrent booking logic, ensuring the OptimisticLockException is triggered and handled correctly when two threads target the same seat.