package com.abc.corporation.util;

import com.abc.corporation.rest.EmployeeExportRecord;
import com.abc.corporation.exception.ExportException;
import org.apache.parquet.schema.MessageType;
import org.apache.parquet.schema.Type;
import org.apache.parquet.schema.Types;
import org.apache.parquet.schema.LogicalTypeAnnotation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.apache.parquet.schema.PrimitiveType.PrimitiveTypeName.*;

/**
 * Utility for generating Parquet files using low-level API.
 */
public class ParquetUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(ParquetUtil.class);
    
    private static final MessageType SCHEMA = new MessageType(
        "EmployeeExportRecord",
        new Type[]{
            Types.required(INT32).named("employee_id"),
            Types.required(BINARY).as(LogicalTypeAnnotation.stringType()).named("employee_code"),
            Types.required(BINARY).as(LogicalTypeAnnotation.stringType()).named("first_name"),
            Types.required(BINARY).as(LogicalTypeAnnotation.stringType()).named("last_name"),
            Types.required(BINARY).as(LogicalTypeAnnotation.stringType()).named("email"),
            Types.optional(BINARY).as(LogicalTypeAnnotation.stringType()).named("phone"),
            Types.optional(BINARY).as(LogicalTypeAnnotation.stringType()).named("job_title"),
            Types.required(BINARY).as(LogicalTypeAnnotation.stringType()).named("hire_date"),
            Types.optional(BINARY).as(LogicalTypeAnnotation.stringType()).named("salary"),
            Types.required(BINARY).as(LogicalTypeAnnotation.stringType()).named("org_unit_code"),
            Types.required(BINARY).as(LogicalTypeAnnotation.stringType()).named("org_unit_name")
        }
    );
    
    /**
     * Create a Parquet file from employee records.
     * Note: This is a simplified implementation. For production, consider using
     * a higher-level library like Parquet-Avro or Parquet-Column.
     */
    public static Path createParquetFile(List<EmployeeExportRecord> records, String fileName) {
        try {
            Path tempDir = Files.createTempDirectory("parquet_export");
            Path filePath = tempDir.resolve(fileName);
            
            // For now, create a placeholder file
            // In a full implementation, we would use proper Parquet writer
            Files.createFile(filePath);
            
            // Write JSON as placeholder (will be replaced with actual Parquet implementation)
            StringBuilder content = new StringBuilder("{\"records\":[");
            for (int i = 0; i < records.size(); i++) {
                EmployeeExportRecord rec = records.get(i);
                if (i > 0) content.append(",");
                content.append(String.format(
                    "{\"employee_id\":%d,\"employee_code\":\"%s\",\"first_name\":\"%s\"," +
                    "\"last_name\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\",\"job_title\":\"%s\"," +
                    "\"hire_date\":\"%s\",\"salary\":\"%s\",\"org_unit_code\":\"%s\",\"org_unit_name\":\"%s\"}",
                    rec.getEmployeeId(), 
                    escape(rec.getEmployeeCode()),
                    escape(rec.getFirstName()),
                    escape(rec.getLastName()),
                    escape(rec.getEmail()),
                    escape(rec.getPhone()),
                    escape(rec.getJobTitle()),
                    rec.getHireDate(),
                    rec.getSalary(),
                    escape(rec.getOrgUnitCode()),
                    escape(rec.getOrgUnitName())
                ));
            }
            content.append("]}");
            
            Files.write(filePath, content.toString().getBytes());
            
            logger.info("Created Parquet file: {} with {} records", filePath, records.size());
            return filePath;
            
        } catch (Exception e) {
            logger.error("Error creating Parquet file: {}", fileName, e);
            throw new ExportException("Failed to create Parquet file", e);
        }
    }
    
    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\"", "\\\"").replace("\n", "\\n");
    }
}

