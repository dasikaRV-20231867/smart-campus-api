/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartcampus.resource;

import com.smartcampus.application.DataStore;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author Dasika Ruvishan
 */

/**
 * Part 3 - Sensor Operations & Linking
 * Base path: /api/v1/sensors
 *
 * POST /                    → register sensor (validates roomId)
 * GET /?type={type}         → list sensors, optionally filtered by type
 * GET /{sensorId}           → get sensor detail
 * DELETE /{sensorId}        → delete sensor
 * {sensorId}/readings       → sub-resource locator → SensorReadingResource
 *
 * @Consumes(APPLICATION_JSON): If a client sends text/plain or application/xml,
 * JAX-RS returns 415 Unsupported Media Type automatically — the method is never invoked.
 *
 * QueryParam vs PathParam for filtering:
 * - QueryParam (?type=CO2) is semantically correct: it operates on an existing collection.
 * - PathParam (/sensors/type/CO2) implies a distinct sub-resource, which is wrong here.
 * - QueryParams are optional by design; PathParams imply required segments.
 * - RESTful convention: use path for identity, query for filtering/sorting.
 */

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore store = DataStore.getInstance();

    // GET /api/v1/sensors  (optional ?type=...)
    @GET
    public Response getSensors(@QueryParam("type") String type) {
        Collection<Sensor> all = store.getSensors().values();
        if (type != null && !type.isBlank()) {
            List<Sensor> filtered = all.stream()
                    .filter(s -> s.getType().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
            return Response.ok(filtered).build();
        }
        return Response.ok(all).build();
    }

    // POST /api/v1/sensors
    @POST
    public Response createSensor(Sensor sensor) {
        if (sensor == null || sensor.getId() == null || sensor.getId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Sensor ID is required."))
                    .build();
        }
        // Validate that the referenced roomId actually exists
        if (sensor.getRoomId() == null || !store.getRooms().containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Room", sensor.getRoomId());
        }
        if (store.getSensors().containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "Sensor with ID '" + sensor.getId() + "' already exists."))
                    .build();
        }
        // Register sensor and link it to the room
        store.getSensors().put(sensor.getId(), sensor);
        Room room = store.getRooms().get(sensor.getRoomId());
        room.getSensorIds().add(sensor.getId());

        return Response.created(URI.create("/api/v1/sensors/" + sensor.getId()))
                .entity(sensor)
                .build();
    }

    // GET /api/v1/sensors/{sensorId}
    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Sensor not found: " + sensorId))
                    .build();
        }
        return Response.ok(sensor).build();
    }

    // DELETE /api/v1/sensors/{sensorId}
    @DELETE
    @Path("/{sensorId}")
    public Response deleteSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Sensor not found: " + sensorId))
                    .build();
        }
        // Unlink from its room
        Room room = store.getRooms().get(sensor.getRoomId());
        if (room != null) {
            room.getSensorIds().remove(sensorId);
        }
        store.getSensors().remove(sensorId);
        return Response.ok(Map.of("message", "Sensor '" + sensorId + "' successfully deleted.")).build();
    }

    /**
     * Part 4.1 - Sub-Resource Locator
     * Delegates /sensors/{sensorId}/readings to SensorReadingResource.
     * This is the Sub-Resource Locator pattern: instead of @GET/@POST here,
     * we return a resource CLASS instance. JAX-RS then scans that class for
     * further annotations matching the remaining path.
     *
     * Benefit: Separation of concerns. SensorReadingResource handles only reading logic,
     * keeping this class focused on sensor-level operations. In large APIs, this prevents
     * a single "God controller" and makes testing and maintenance far easier.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadingResource(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }
        return new SensorReadingResource(sensorId);
    }
}
