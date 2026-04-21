/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartcampus.application;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

import com.smartcampus.resource.DiscoveryResource;
import com.smartcampus.resource.RoomResource;
import com.smartcampus.resource.SensorResource;
import com.smartcampus.exception.*;
import com.smartcampus.filter.LoggingFilter;

/**
 *
 * @author Dasika Ruvishan
 */


/**
 * JAX-RS Application entry point.
 * @ApplicationPath sets the base URI for all resources to /api/v1.
 *
 * JAX-RS Lifecycle Note:
 * By default, JAX-RS creates a NEW instance of each resource class per request
 * (request-scoped). This means resource classes are NOT singletons.
 * To safely manage shared in-memory state across requests, we use a Singleton
 * DataStore with ConcurrentHashMap/CopyOnWriteArrayList — thread-safe collections
 * that prevent race conditions without explicit synchronization blocks.
 */
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        // Resources
        classes.add(DiscoveryResource.class);
        classes.add(RoomResource.class);
        classes.add(SensorResource.class);
        // Exception Mappers
        classes.add(RoomNotEmptyExceptionMapper.class);
        classes.add(LinkedResourceNotFoundExceptionMapper.class);
        classes.add(SensorUnavailableExceptionMapper.class);
        classes.add(NotFoundExceptionMapper.class);
        classes.add(GlobalExceptionMapper.class);
        // Filters
        classes.add(LoggingFilter.class);
        return classes;
    }
}