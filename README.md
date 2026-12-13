# cinema-booking-cqrs

A demo application showcasing **CQRS** (Command Query Responsibility Segregation).

It simulates ticket sales for **CineCentral**, a fictional cinema chain. The project is a work in progress.

## What the app does

- Shows the movie listings by city, cinema complex and date.
- Lets customers pick seats and buy tickets for a screening.
- Lets customers view their purchased tickets and cancel them.
- Prevents the same seat from being sold twice.

Writes and reads use separate models: commands are stored in PostgreSQL, while queries are served from Redis. Both sides are synchronized either immediately or eventually (through Kafka).

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 25, Spring Boot 4, Gradle |
| Write model | PostgreSQL, Flyway |
| Read model | Redis |
| Messaging | Apache Kafka |
| Frontend | React, TypeScript, Vite, MUI |
| Tests | JUnit 5, AssertJ |
| Local infrastructure | Docker Compose |
