package com.abc.corporation.dao;

import com.abc.corporation.rest.EmployeeExportRecord;
import org.jooq.DSLContext;
import org.jooq.Result;
import org.jooq.Record;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.abc.corporation.util.DatabaseConnectionUtil.getConnection;

/**
 * Data Access Object for organization and employee data.
 */
public class OrganizationDao {
    
    private static final Logger logger = LoggerFactory.getLogger(OrganizationDao.class);
    
    /**
     * Check if an organization unit exists.
     */
    public boolean orgUnitExists(Integer orgUnitId) {
        try (Connection conn = getConnection()) {
            DSLContext ctx = org.jooq.impl.DSL.using(conn, org.jooq.SQLDialect.MYSQL);
            // Using raw SQL since jOOQ classes will be generated
            String sql = "SELECT COUNT(*) FROM org_unit WHERE org_unit_id = ?";
            Integer count = ctx.fetchOne(sql, orgUnitId).get(0, Integer.class);
            return count != null && count > 0;
        } catch (SQLException e) {
            logger.error("Error checking if org unit exists: {}", orgUnitId, e);
            return false;
        }
    }
    
    /**
     * Get all organization units to export.
     */
    public List<Integer> getOrgUnitsToExport(Integer rootOrgUnitId, boolean includeSubUnits, boolean activeOnly) {
        List<Integer> orgUnitIds = new ArrayList<>();
        
        if (rootOrgUnitId != null) {
            // Start with the specified root org unit
            if (!orgUnitExists(rootOrgUnitId)) {
                throw new IllegalArgumentException("Organization unit not found: " + rootOrgUnitId);
            }
            collectOrgUnitIds(rootOrgUnitId, orgUnitIds, includeSubUnits, activeOnly);
        } else {
            // Export all org units
            try (Connection conn = getConnection()) {
                DSLContext ctx = org.jooq.impl.DSL.using(conn, org.jooq.SQLDialect.MYSQL);
                String sql = "SELECT org_unit_id FROM org_unit" +
                           (activeOnly ? " WHERE is_active = 1" : "");
                Result<?> result = ctx.fetch(sql);
                for (Record record : result) {
                    orgUnitIds.add(record.get(0, Integer.class));
                }
            } catch (SQLException e) {
                logger.error("Error fetching all org units", e);
                throw new RuntimeException("Failed to fetch org units", e);
            }
        }
        
        return orgUnitIds;
    }
    
    /**
     * Recursively collect org unit IDs including children.
     */
    private void collectOrgUnitIds(Integer parentId, List<Integer> orgUnitIds, 
                                   boolean includeSubUnits, boolean activeOnly) {
        try (Connection conn = getConnection()) {
            DSLContext ctx = org.jooq.impl.DSL.using(conn, org.jooq.SQLDialect.MYSQL);
            String sql = "SELECT org_unit_id FROM org_unit WHERE parent_id = ?" +
                        (activeOnly ? " AND is_active = 1" : "");
            Result<?> result = ctx.fetch(sql, parentId);
            
            for (Record record : result) {
                Integer orgUnitId = record.get(0, Integer.class);
                orgUnitIds.add(orgUnitId);
                
                if (includeSubUnits) {
                    collectOrgUnitIds(orgUnitId, orgUnitIds, true, activeOnly);
                }
            }
        } catch (SQLException e) {
            logger.error("Error collecting org unit ids for parent: {}", parentId, e);
        }
    }
    
    /**
     * Get employees for organizational units with org unit details.
     */
    public List<EmployeeExportRecord> getEmployeesForOrgUnits(List<Integer> orgUnitIds, boolean activeOnly) {
        List<EmployeeExportRecord> employees = new ArrayList<>();
        
        if (orgUnitIds.isEmpty()) {
            return employees;
        }
        
        try (Connection conn = getConnection()) {
            DSLContext ctx = org.jooq.impl.DSL.using(conn, org.jooq.SQLDialect.MYSQL);
            StringBuilder sql = new StringBuilder(
                "SELECT e.employee_id, e.employee_code, e.first_name, e.last_name, " +
                "e.email, e.phone, e.job_title, e.hire_date, e.salary, " +
                "o.org_unit_code, o.org_unit_name " +
                "FROM employee e " +
                "INNER JOIN org_unit o ON e.org_unit_id = o.org_unit_id " +
                "WHERE e.org_unit_id IN (")
                .append(String.join(",", Collections.nCopies(orgUnitIds.size(), "?")))
                .append(")");
            
            if (activeOnly) {
                sql.append(" AND e.is_active = 1");
            }
            
            Result<?> result = ctx.fetch(sql.toString(), orgUnitIds.toArray());
            
            for (Record record : result) {
                EmployeeExportRecord employee = new EmployeeExportRecord();
                employee.setEmployeeId(record.get("employee_id", Integer.class));
                employee.setEmployeeCode(record.get("employee_code", String.class));
                employee.setFirstName(record.get("first_name", String.class));
                employee.setLastName(record.get("last_name", String.class));
                employee.setEmail(record.get("email", String.class));
                employee.setPhone(record.get("phone", String.class));
                employee.setJobTitle(record.get("job_title", String.class));
                employee.setHireDate(record.get("hire_date", LocalDate.class));
                employee.setSalary(record.get("salary", BigDecimal.class));
                employee.setOrgUnitCode(record.get("org_unit_code", String.class));
                employee.setOrgUnitName(record.get("org_unit_name", String.class));
                
                employees.add(employee);
            }
        } catch (SQLException e) {
            logger.error("Error fetching employees for org units", e);
            throw new RuntimeException("Failed to fetch employees", e);
        }
        
        return employees;
    }
    
    /**
     * Get org unit code by ID.
     */
    public String getOrgUnitCode(Integer orgUnitId) {
        try (Connection conn = getConnection()) {
            DSLContext ctx = org.jooq.impl.DSL.using(conn, org.jooq.SQLDialect.MYSQL);
            String sql = "SELECT org_unit_code FROM org_unit WHERE org_unit_id = ?";
            Record record = ctx.fetchOne(sql, orgUnitId);
            return record != null ? record.get(0, String.class) : null;
        } catch (SQLException e) {
            logger.error("Error fetching org unit code for id: {}", orgUnitId, e);
            return null;
        }
    }
}



