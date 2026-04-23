Smart Campus Sensor & Room Management API

A RESTful API built with “JAX-RS (Jersey)” and an embedded “Grizzly HTTP server” for the University of Westminster's Client-Server Architectures module.

API Overview

This API manages university campus "Rooms" and "Sensors" (such as CO2, Temperature, Occupancy, etc.) and maintains historical "Sensor Readings." It adheres to REST architectural principles, ensuring proper resource nesting, custom exception handling, and request/response logging.

Base URL: http://localhost:8080/api/v1

| Resource             | Path                                    |
|--------------------- |-------------------------------------|
| Discovery            |  `GET /api/v1`                           |
| Rooms            | `/api/v1/rooms`                         |
| Sensors          | `/api/v1/sensors`                       |
| Sensor Readings  | `/api/v1/sensors/{sensorId}/readings`   |


Build & Run Instructions

Prerequisites

- Java 11+
- Apache Maven 3.8+

Steps

1. Clone the repository
• cd smart-campus-api
• git clone https://github.com/YOUR_USERNAME/smart-campus-api.git

2. Build the fat JAR
• mvn clean package

3. Run the server

• java -jar target/smart-campus-api-1.0-SNAPSHOT.jar

The server starts at http://localhost:8080/api/v1

Sample curl Commands

1. Discovery Endpoint
• curl -X GET http://localhost:8080/api/v1

2. Create a Room
• curl -X POST http://localhost:8080/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id":"HALL-01","name":"Main Hall","capacity":200}'

3. Get All Rooms
• curl -X GET http://localhost:8080/api/v1/rooms

4. Create a Sensor (valid roomId)
• curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: application/json" \
-d'{"id":"CO2-999","type":"CO2","status":"
 ACTIVE","currentValue":350.0,"roomId":"HALL-01"}'

5. Create a Sensor with invalid roomId (triggers 422)
• curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id":"CO2-BAD","type":"CO2","status":"ACTIVE","currentValue":350.0,"roomId":"FAKE-999"}'

6. Filter Sensors by Type
• curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2"

7. Post a Sensor Reading
• curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d '{"value":24.7}'

8. Get Sensor Reading History
• curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings

9. Post Reading to MAINTENANCE sensor (triggers 403)
• curl -X POST http://localhost:8080/api/v1/sensors/OCC-001/readings \
-H "Content-Type: application/json" \
-d '{"value":5.0}'

10. Delete Room with active sensors (triggers 409)
• curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301



Report: Answers to Coursework Questions

Part 1.1 — JAX-RS Resource Lifecycle

By default, JAX-RS creates a new instance of each resource class for every incoming HTTP request (request-scoped). The JAX-RS runtime does not act as a singleton container; instead, it instantiates, uses, and discards the resource object for each request.

This design has significant implications for managing in-memory data. Because each request receives a fresh object, instance variables cannot store shared state — they will be reset with every request. To safely share data across requests, this project uses a Singleton `DataStore` class. Within this class, `ConcurrentHashMap` is utilized for rooms and sensors, while `CopyOnWriteArrayList` is employed for readings; both are thread-safe data structures. These choices ensure that concurrent requests from multiple clients do not cause race conditions, lost updates, or `ConcurrentModificationException`, all without requiring explicit `synchronized` blocks.

An alternative approach would be to annotate resource classes with `@Singleton`. However, this shifts the responsibility for thread safety to the resource class itself, making it more challenging to maintain. The Singleton pattern of the DataStore is cleaner and more testable.

Part 1.2 — HATEOAS

HATEOAS (Hypermedia As The Engine Of Application State) is the principle that REST API responses should include links to related resources and available actions, rather than requiring clients to construct URLs from external documentation.

This benefits client developers in several ways: clients can discover the entire API structure from a single entry point (`GET /api/v1`) without needing to read or maintain static documentation. If the server changes a URL path, clients that follow links dynamically do not break. It also reduces coupling — the client does not need to hard-code URI patterns. In contrast, static documentation quickly becomes outdated and forces clients to embed server-side URL conventions into their own logic, creating tight coupling. HATEOAS treats the API itself as a self-navigating graph.

---

### Part 2.1 — ID-only vs Full Object in List Responses

Returning **only IDs** reduces network bandwidth significantly for large collections, but forces clients to make N additional requests to retrieve details — the classic "N+1 request problem." This increases latency, API call volume, and client-side complexity.

Returning **full objects** increases response payload size but is often the better choice for bounded, manageable collections (such as campus rooms), since clients can render the full list in a single round-trip. For this API, full room objects are returned because the dataset is bounded and the extra data (name, capacity, sensorIds) is always needed by facilities management dashboards.

---

### Part 2.2 — Idempotency of DELETE

Yes, DELETE is **idempotent** in this implementation. Idempotency means that sending the same request multiple times produces the same server state as sending it once.

- **First DELETE** on a valid room: removes the room → returns `200 OK`.
- **Second DELETE** on the same room: the room no longer exists → returns `404 Not Found`.

In both cases, the end server state is identical: the room does not exist. The HTTP status codes differ, but that is acceptable — idempotency concerns *state*, not *response codes*. This is consistent with RFC 9110, which defines idempotency in terms of server-side effects, not response bodies.

---

### Part 3.1 — @Consumes and Content-Type Mismatch

`@Consumes(MediaType.APPLICATION_JSON)` declares that the method only accepts `application/json` request bodies. If a client sends `Content-Type: text/plain` or `application/xml`, **JAX-RS automatically returns HTTP 415 Unsupported Media Type** before the method is ever invoked. The Jersey runtime inspects the `Content-Type` header, finds no matching `@Consumes` annotation, and rejects the request at the framework level. This protects the method from receiving malformed or unexpected data formats without any additional developer code.

---

### Part 3.2 — @QueryParam vs @PathParam for Filtering

`@QueryParam` (`/sensors?type=CO2`) is the correct design for filtering because:

1. **Semantic correctness**: The path `/api/v1/sensors` identifies the collection. A query string *refines* that collection — it does not identify a different resource.
2. **Optionality**: Query parameters are naturally optional. `@PathParam` segments are mandatory — omitting them results in a different route or a 404.
3. **Multiple filters**: Query strings support multiple simultaneous filters (`?type=CO2&status=ACTIVE`) elegantly. Encoding this in the path produces ugly, non-scalable URLs (`/sensors/type/CO2/status/ACTIVE`).
4. **REST convention**: Path segments identify *resources*; query strings perform *operations on* resources such as filtering, sorting, and pagination.

Using `/api/v1/sensors/type/CO2` would imply that `type` is a distinct sub-resource of `sensors`, which is semantically wrong and confusing for API consumers.

---

### Part 4.1 — Sub-Resource Locator Pattern

The Sub-Resource Locator pattern delegates handling of a URL segment to a separate resource class instead of defining all handlers in one class. In `SensorResource`, the method annotated with `@Path("/{sensorId}/readings")` returns a `SensorReadingResource` **instance** rather than a response. JAX-RS then scans that new class for `@GET`, `@POST`, etc. annotations to match the remaining path.

Benefits in large APIs:
- **Single Responsibility**: `SensorResource` manages sensors; `SensorReadingResource` manages readings. Each class has one clear job.
- **Reduced complexity**: A single controller handling `/sensors`, `/sensors/{id}`, `/sensors/{id}/readings`, and `/sensors/{id}/readings/{rid}` becomes a "God class" — hard to read, test, and maintain.
- **Independent testability**: `SensorReadingResource` can be unit-tested in isolation without instantiating the full sensor resource.
- **Reusability**: The reading resource could, in principle, be reused by other parent resources.

---

### Part 5.2 — Why 422 over 404 for Missing roomId Reference

`404 Not Found` means the **URL being requested** does not exist on the server. However, when a client POSTs a valid JSON body to `/api/v1/sensors` with a `roomId` that doesn't exist, the endpoint itself (`/api/v1/sensors`) is perfectly valid and was found successfully.

`422 Unprocessable Entity` is more semantically accurate because it signals that the **request was received, understood, and parsed correctly**, but contains a **semantic error** — a broken internal reference. The JSON is syntactically valid; the problem is that a foreign-key constraint inside it fails. HTTP 422 was introduced precisely for this: valid syntax, invalid semantics. Using 404 here would mislead clients into thinking the wrong URL was requested.

---

### Part 5.4 — Cybersecurity Risks of Exposing Stack Traces

Exposing raw Java stack traces to external API consumers presents several serious security risks:

1. **Internal package and class names**: Attackers can map the application's internal architecture (e.g., `com.smartcampus.resource.SensorResource` reveals the package structure).
2. **Library names and versions**: Stack traces reveal third-party dependencies (e.g., `org.glassfish.jersey 2.39.1`). Attackers cross-reference these with known CVEs (Common Vulnerabilities and Exposures) to find exploitable vulnerabilities.
3. **Server-side file paths and line numbers**: Absolute paths (e.g., `/home/app/src/main/java/...`) reveal server directory structures and potentially the OS.
4. **Business logic exposure**: The call sequence in a stack trace reveals how the application processes requests, making it easier to craft targeted attack payloads.
5. **Sensitive data leakage**: Exception messages sometimes inadvertently contain database query strings, configuration values, or user data.

The Global `ExceptionMapper<Throwable>` in this project ensures the full stack trace is only logged server-side, while the client receives only a generic, safe `500 Internal Server Error` JSON response.

---

### Part 5.5 — Why Use Filters for Cross-Cutting Concerns

Using JAX-RS filters for logging (and similarly for authentication, CORS headers, or rate-limiting) is superior to inserting `Logger.info()` calls into every resource method for several reasons:

1. **DRY (Don't Repeat Yourself)**: One filter class handles all 15+ endpoints. Adding per-method logging means editing every method — a maintenance nightmare.
2. **Separation of concerns**: Resource methods should contain business logic only. Logging is infrastructure. Mixing them violates the Single Responsibility Principle.
3. **Completeness**: Filters run on **every request**, including ones that fail before reaching resource methods (e.g., 415 Unsupported Media Type rejections). Manual logging inside methods would miss these.
4. **Centralized control**: Disabling or changing the log format requires editing one file, not searching across the entire codebase.
5. **Consistency**: Guaranteed uniform log format across all endpoints without relying on developers remembering to add log statements.

---

## 🏗️ Technology Stack

- **Language**: Java 11
- **Framework**: JAX-RS (Jersey 2.39.1) — *Spring Boot is NOT used*
- **Server**: Grizzly2 embedded HTTP server
- **Data Storage**: `ConcurrentHashMap` & `CopyOnWriteArrayList` — *No database used*
- **JSON**: Jackson (via jersey-media-json-jackson)
- **Build Tool**: Apache Maven

