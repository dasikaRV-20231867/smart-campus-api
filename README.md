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
- **Build Tool**: Apache Maven

