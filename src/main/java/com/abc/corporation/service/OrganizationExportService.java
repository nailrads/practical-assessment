package com.abc.corporation.service;

import com.abc.corporation.dao.OrganizationDao;
import com.abc.corporation.exception.OrgUnitNotFoundException;
import com.abc.corporation.rest.EmployeeExportRecord;
import com.abc.corporation.util.ParquetUtil;
import com.abc.corporation.util.ZipUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Service for exporting organizational data.
 */
public class OrganizationExportService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrganizationExportService.class);
    
    private final OrganizationDao organizationDao;
    
    public OrganizationExportService() {
        this.organizationDao = new OrganizationDao();
    }
    
    /**
     * Export organizational data as ZIP containing Parquet files.
     */
    public Path exportOrganizationData(Integer orgUnitId, boolean includeSubUnits, boolean activeOnly) {
        logger.info("Starting export for orgUnitId={}, includeSubUnits={}, activeOnly={}", 
                   orgUnitId, includeSubUnits, activeOnly);
        
        try {
            // Validate org unit if specified
            if (orgUnitId != null && !organizationDao.orgUnitExists(orgUnitId)) {
                throw new OrgUnitNotFoundException("Organization unit not found: " + orgUnitId);
            }
            
            // Get all org units to export
            List<Integer> orgUnitIds = organizationDao.getOrgUnitsToExport(orgUnitId, includeSubUnits, activeOnly);
            logger.info("Found {} organizational units to export", orgUnitIds.size());
            
            if (orgUnitIds.isEmpty()) {
                logger.warn("No organizational units found to export");
                throw new RuntimeException("No organizational units found");
            }
            
            // Fetch employees grouped by org unit
            Map<Integer, List<EmployeeExportRecord>> employeesByOrgUnit = 
                fetchEmployeesByOrgUnit(orgUnitIds, activeOnly);
            
            // Generate Parquet files for each org unit
            Map<String, Path> parquetFiles = generateParquetFiles(employeesByOrgUnit);
            
            // Create ZIP file with manifest
            Path zipPath = ZipUtil.createZipFile(parquetFiles);
            
            // Cleanup temporary Parquet files
            cleanupTempFiles(parquetFiles.values());
            
            logger.info("Export completed successfully: {}", zipPath);
            return zipPath;
            
        } catch (Exception e) {
            logger.error("Error during export", e);
            throw new RuntimeException("Export failed", e);
        }
    }
    
    /**
     * Fetch employees grouped by org unit.
     */
    private Map<Integer, List<EmployeeExportRecord>> fetchEmployeesByOrgUnit(
            List<Integer> orgUnitIds, boolean activeOnly) {
        
        Map<Integer, List<EmployeeExportRecord>> employeesByOrgUnit = new HashMap<>();
        List<EmployeeExportRecord> allEmployees = organizationDao.getEmployeesForOrgUnits(orgUnitIds, activeOnly);
        
        for (EmployeeExportRecord employee : allEmployees) {
            // Find the org unit for this employee
            for (Integer orgUnitId : orgUnitIds) {
                String orgUnitCode = organizationDao.getOrgUnitCode(orgUnitId);
                if (orgUnitCode != null && orgUnitCode.equals(employee.getOrgUnitCode())) {
                    employeesByOrgUnit.computeIfAbsent(orgUnitId, k -> new ArrayList<>()).add(employee);
                    break;
                }
            }
        }
        
        return employeesByOrgUnit;
    }
    
    /**
     * Generate Parquet files for each org unit.
     */
    private Map<String, Path> generateParquetFiles(
            Map<Integer, List<EmployeeExportRecord>> employeesByOrgUnit) {
        
        Map<String, Path> parquetFiles = new HashMap<>();
        
        for (Map.Entry<Integer, List<EmployeeExportRecord>> entry : employeesByOrgUnit.entrySet()) {
            Integer orgUnitId = entry.getKey();
            List<EmployeeExportRecord> employees = entry.getValue();
            
            String orgUnitCode = organizationDao.getOrgUnitCode(orgUnitId);
            if (orgUnitCode != null) {
                String fileName = orgUnitCode + "_employees.parquet";
                Path parquetPath = ParquetUtil.createParquetFile(employees, fileName);
                parquetFiles.put(orgUnitCode.replace("-", "_"), parquetPath);
            }
        }
        
        return parquetFiles;
    }
    
    /**
     * Cleanup temporary files.
     */
    private void cleanupTempFiles(Collection<Path> tempPaths) {
        for (Path tempPath : tempPaths) {
            try {
                if (Files.exists(tempPath)) {
                    Files.delete(tempPath);
                    // Also try to delete parent temp directory if empty
                    Path parentDir = tempPath.getParent();
                    if (Files.exists(parentDir) && Files.isDirectory(parentDir)) {
                        try {
                            Files.delete(parentDir);
                        } catch (Exception ignored) {
                            // Ignore if directory not empty
                        }
                    }
                }
            } catch (IOException e) {
                logger.warn("Failed to cleanup temp file: {}", tempPath, e);
            }
        }
    }
}



