/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartcampus.filter;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 *
 * @author Dasika Ruvishan
 */

/**
 * Part 5.5 - API Request & Response Logging Filter
 *
 * Implements both ContainerRequestFilter (inbound) and ContainerResponseFilter (outbound).
 * Logs HTTP method + URI on every request, and status code on every response.
 *
 * Why use filters instead of Logger.info() in every resource method:
 * - DRY principle: one class handles all logging — no duplication across 10+ methods.
 * - Cross-cutting concerns (logging, auth, CORS) belong in filters, not business logic.
 * - Adding/removing logging requires touching ONE file, not every resource class.
 * - Filters run even when exceptions are thrown — resource-level logs may be skipped.
 * - Easier to unit-test logging behaviour independently of resource logic.
 */

@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info(String.format("[REQUEST]  %s %s",
                requestContext.getMethod(),
                requestContext.getUriInfo().getRequestUri().toString()));
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        LOGGER.info(String.format("[RESPONSE] %s %s → HTTP %d",
                requestContext.getMethod(),
                requestContext.getUriInfo().getRequestUri().toString(),
                responseContext.getStatus()));
    }
}