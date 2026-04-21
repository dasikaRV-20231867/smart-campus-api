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

/**
 *
 * @author Dasika Ruvishan
 */

/**
 * Part 5.2 - Maps LinkedResourceNotFoundException → HTTP 422 Unprocessuble Entity
 *
 * Why 422 over 404:
 * - 404 means "the URL/resource you requested was not found."
 * - 422 means "the request is syntactically valid JSON, but semantically incorrect
 *   because a referenced entity (roomId) does not exist."
 * The payload was received and parsed successfully — the issue is a broken foreign-key
 * reference inside it. 422 precisely communicates this semantic validation failure.
 */

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", 422);
        error.put("error", "Unprocessable Entity");
        error.put("message", "The referenced " + ex.getResourceType()
                + " with ID '" + ex.getResourceId() + "' does not exist in the system. "
                + "Ensure the referenced resource exists before creating a dependent entity.");
        error.put("missingResourceType", ex.getResourceType());
        error.put("missingResourceId", ex.getResourceId());

        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
