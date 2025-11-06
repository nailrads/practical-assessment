package com.abc.corporation.rest;

import com.abc.corporation.exception.OrgUnitNotFoundException;
import com.abc.corporation.service.OrganizationExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;

/**
 * RESTful endpoint for exporting organizational data.
 */
@Path("/v1/export")
public class OrganizationExportResource {
    
    private static final Logger logger = LoggerFactory.getLogger(OrganizationExportResource.class);
    private final OrganizationExportService exportService;
    
    public OrganizationExportResource() {
        this.exportService = new OrganizationExportService();
    }
    
    @GET
    @Path("/organization-data")
    @Produces("application/zip")
    public Response exportOrganizationData(
            @QueryParam("orgUnitId") Integer orgUnitId,
            @QueryParam("includeSubUnits") @DefaultValue("false") boolean includeSubUnits,
            @QueryParam("activeOnly") @DefaultValue("true") boolean activeOnly) {
        
        logger.info("Received export request: orgUnitId={}, includeSubUnits={}, activeOnly={}", 
                   orgUnitId, includeSubUnits, activeOnly);
        
        try {
            java.nio.file.Path zipPath = exportService.exportOrganizationData(orgUnitId, includeSubUnits, activeOnly);
            String fileName = zipPath.getFileName().toString();
            
            StreamingOutput stream = output -> {
                try (FileInputStream fis = new FileInputStream(zipPath.toFile())) {
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        output.write(buffer, 0, length);
                    }
                    output.flush();
                } finally {
                    try {
                        Files.deleteIfExists(zipPath);
                    } catch (IOException ex) {
                        logger.warn("Failed to delete temporary ZIP file: {}", zipPath, ex);
                    }
                    try {
                        java.nio.file.Path parentDir = zipPath.getParent();
                        if (parentDir != null && Files.exists(parentDir) && Files.isDirectory(parentDir)) {
                            Files.delete(parentDir);
                        }
                    } catch (Exception ignore) {
                        // Ignore parent dir cleanup failures
                    }
                }
            };
            
            return Response.ok(stream)
                    .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                    .header("Content-Type", "application/zip")
                    .build();
                    
        } catch (OrgUnitNotFoundException e) {
            logger.error("Organization unit not found", e);
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Organization unit not found\"}")
                    .build();
                    
        } catch (Exception e) {
            logger.error("Error exporting organization data", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Failed to export organization data\"}")
                    .build();
        }
    }
}



