package com.abc.corporation.config;

import com.abc.corporation.rest.OrganizationExportResource;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Set;

/**
 * JAX-RS application configuration.
 */
@ApplicationPath("/")
public class ApplicationConfig extends Application {
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new java.util.HashSet<>();
        resources.add(OrganizationExportResource.class);
        return resources;
    }
}



