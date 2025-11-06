package com.abc.corporation.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.json.Json;
import javax.json.JsonObjectBuilder;

/**
 * Utility for creating ZIP files with manifest.
 */
public class ZipUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(ZipUtil.class);
    private static final DateTimeFormatter DATETIME_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    /**
     * Create a ZIP file containing multiple Parquet files and a manifest.
     */
    public static Path createZipFile(Map<String, Path> parquetFiles) throws IOException {
        String zipFileName = "org_export_" + LocalDateTime.now().format(DATETIME_FORMATTER) + ".zip";
        Path zipPath = Files.createTempFile("export_", zipFileName);
        
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath.toFile()))) {
            // Create and add manifest.json
            JsonObjectBuilder manifestBuilder = Json.createObjectBuilder()
                .add("export_date", LocalDateTime.now().toString())
                .add("file_count", parquetFiles.size());
            
            JsonObjectBuilder filesBuilder = Json.createObjectBuilder();
            for (Map.Entry<String, Path> entry : parquetFiles.entrySet()) {
                filesBuilder.add(entry.getKey(), entry.getValue().getFileName().toString());
            }
            manifestBuilder.add("files", filesBuilder);
            
            String manifestJson = manifestBuilder.build().toString();
            byte[] manifestBytes = manifestJson.getBytes();
            
            ZipEntry manifestEntry = new ZipEntry("manifest.json");
            zos.putNextEntry(manifestEntry);
            zos.write(manifestBytes);
            zos.closeEntry();
            
            // Add Parquet files
            for (Map.Entry<String, Path> entry : parquetFiles.entrySet()) {
                String fileName = entry.getKey() + ".parquet";
                Path parquetFile = entry.getValue();
                
                ZipEntry fileEntry = new ZipEntry(fileName);
                zos.putNextEntry(fileEntry);
                
                try (FileInputStream fis = new FileInputStream(parquetFile.toFile())) {
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                }
                
                zos.closeEntry();
            }
        }
        
        logger.info("Created ZIP file: {} with {} files", zipPath, parquetFiles.size() + 1);
        return zipPath;
    }
}



