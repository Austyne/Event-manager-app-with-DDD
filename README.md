# Campus Event Manager

A **Java 21 and Spring Boot** REST API for scheduling campus events, reserving rooms and managing attendance. I used domain-driven design to keep room bookings and events separate while enforcing a shared rule. An event needs a room before it can be scheduled.

[Event creation](src/main/java/com/campus/eventmanager/catalog/event/application/service/impl/EventServiceCommandImpl.java) and [room reservation](src/main/java/com/campus/eventmanager/catalog/booking/application/service/impl/BookingCommandServiceImpl.java) run in a single transaction. If a booking check throws a runtime exception, Spring rolls back the event write. An organiser can then try a different room or time.

## Follow an event through the system

```mermaid
flowchart TD
    C["Event controller"] -->|"Create or edit"| E["Event command service"]
    C -->|"List or look up"| R["Event query service"]
    E -->|"Reserve a room"| B["Booking service"]
    B -->|"Check availability"| A["Room repository"]
    E -->|"Save event"| D["JPA repositories"]
    B -->|"Save booking"| D
    R -->|"Read events"| D
    E -->|"EventUpdatedEvent"| N["Notification listener"]
    N -->|"Record status"| S["Notification service"]
    S --> M["Mock email adapter"]
```

The [catalogue](src/main/java/com/campus/eventmanager/catalog/) groups code by domain. Each feature keeps its HTTP controllers, application services, domain objects and persistence adapters together. [Identity and access management](src/main/java/com/campus/eventmanager/iam/) handles login and JWTs.

| Question | Where to look |
| --- | --- |
| Who can create an event? | The [command service](src/main/java/com/campus/eventmanager/catalog/event/application/service/impl/EventServiceCommandImpl.java) checks the caller’s role and rejects duplicate event names. |
| Can the room hold everyone? | The [event model](src/main/java/com/campus/eventmanager/catalog/event/domain/model/Event.java) checks capacity when a room is reassigned. |
| What happens after a schedule change? | The [listener](src/main/java/com/campus/eventmanager/catalog/notification/application/listener/NotificationListener.java) prepares notifications for the organiser and attendees. The [email adapter](src/main/java/com/campus/eventmanager/catalog/notification/infrastructure/service/MockEmailService.java) simulates delivery. |
| How do API responses stay separate from database entities? | [MapStruct mappings](src/main/java/com/campus/eventmanager/catalog/event/infrastructure/mapper/EventMapper.java) translate between the persistence and domain models. A [DTO mapper](src/main/java/com/campus/eventmanager/catalog/event/application/mapper/EventDTOMapper.java) builds responses. |

## Run locally

Use **JDK 21**. The project includes a Maven wrapper and uses an in-memory H2 database. Run these commands from the repository root in a Bash shell with OpenSSL installed. The generated signing key lasts for the current shell session.

```bash
export JWT_SECRET_KEY="$(openssl rand -base64 32)"
sh mvnw spring-boot:run
```

On Windows, set `JWT_SECRET_KEY` to a Base64-encoded random 32-byte value and use `.\mvnw.cmd spring-boot:run`. To choose another port, set `SERVER_PORT` before starting the application.

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) or the [OpenAPI document](http://localhost:8080/v3/api-docs). The [initialiser](src/main/java/com/campus/eventmanager/shared/application/repository/Dbinitializer.java) loads sample data at startup. Local changes disappear when the application stops.

## Try the API

1. In Swagger UI, use `POST /api/auth/register/student` with a test username of at least four characters, an email and a password.
2. Call `POST /api/auth/login` with the username and password. Copy the returned `accessToken` into **Authorize**.
3. Call `GET /api/event` to list events, then open a record with `GET /api/event/{id}`.
4. Query `GET /api/room` with an ISO 8601 `startDate`, such as `2030-10-15T09:00:00Z`. The result describes availability at that instant.
5. Call `GET /api/notifications` to see the signed-in user’s notifications.

## Tests

Run the full suite or focus on the two services involved in scheduling.

```bash
sh mvnw test
sh mvnw -Dtest=EventCommandServiceTest,BookingCommandServiceImplTest test
```

The [test directory](src/test/java/com/campus/eventmanager/) contains 144 JUnit test methods across 18 files. Useful starting points are [room availability](src/test/java/com/campus/eventmanager/catalog/booking/application/service/impl/BookingCommandServiceTest.java), [event permissions](src/test/java/com/campus/eventmanager/catalog/event/service/EventCommandServiceTest.java), [notification failures](src/test/java/com/campus/eventmanager/catalog/notification/application/service/NotificationCommandServiceTest.java) and [authentication](src/test/java/com/campus/eventmanager/iam/service/AuthServiceImplTest.java).

---

Developed as the Software Craftsmanship project (`softwareCraftsmanshipProject`).
