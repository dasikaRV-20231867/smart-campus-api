/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartcampus.application;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 *
 * @author Dasika Ruvishan
 */

/**
 * Singleton in-memory data store.
 * Using ConcurrentHashMap and CopyOnWriteArrayList ensures thread-safety
 * without explicit synchronization in resource classes.
 */

public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    // Maps: id -> object
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    // sensorId -> list of readings
    private final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    private DataStore() {
        // Seed some demo data
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-101", "Computer Lab", 30);
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);

        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 400.0, "LAB-101");
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "LIB-301");
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);

        r1.getSensorIds().add(s1.getId());
        r1.getSensorIds().add(s3.getId());
        r2.getSensorIds().add(s2.getId());

        readings.put(s1.getId(), new CopyOnWriteArrayList<>());
        readings.put(s2.getId(), new CopyOnWriteArrayList<>());
        readings.put(s3.getId(), new CopyOnWriteArrayList<>());
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    public Map<String, Room> getRooms() { 
        return rooms; 
    }
    public Map<String, Sensor> getSensors() { 
        return sensors; 
    }

    public List<SensorReading> getReadingsForSensor(String sensorId) {
        readings.putIfAbsent(sensorId, new CopyOnWriteArrayList<>());
        return readings.get(sensorId);
    }
}