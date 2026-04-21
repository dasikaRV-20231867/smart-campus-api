/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartcampus.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Dasika Ruvishan
 */

/**
 * Part 5.4 - Global Safety Net: catches ALL uncaught Throwables.
 * Returns a clean HTTP 500 with NO stack trace exposed to the client.
 *
 * Cybersecurity risk of exposing stack traces:
 * - Stack traces reveal internal package/class names → attacker maps your codebase.
 * - Library names and versions are exposed → attacker targets known CVEs.
 * - File paths and line numbers reveal server structure.
 * - Business logic flow is visible → attacker understands your validation logic gaps.
 * - Exception messages may leak sensitive data (e.g., SQL queries, config values).
 * A generic 500 response reveals none of this, while the real error is logged server-side.
 */

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable throwable) {
        // Log full details server-side for debugging — never send to client
        LOGGER.log(Level.SEVERE, "Unhandled exception caught by global safety net: "
                + throwable.getClass().getName(), throwable);

        Map<String, Object> error = new HashMap<>();
        error.put("status", 500);
        error.put("error", "Internal Server Error");
        error.put("message", "An unexpected error occurred. Please contact support if this persists.");

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}