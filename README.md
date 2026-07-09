# TowFlow Backend

Spring Boot backend for the TowFlow transport-request marketplace
(customers post transport requests, towing companies bid with offers).

## Status
Work in progress — currently implemented:
- Database design (`src/main/resources/schema-design.sql`)
- JPA entities (`entity/`)
- Repositories (`repository/`)
- REST controller structure + DTOs (`controller/`, `dto/`)

Not yet implemented: service layer, security/JWT, business logic.
See project issues / commits for progress.

## Stack
Java 21, Spring Boot 3.3, Spring Data JPA, Spring Security, PostgreSQL, Flyway, JWT (jjwt), Lombok.
