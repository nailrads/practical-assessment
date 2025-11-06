## Database Setup

### Option 1: Initialization database

```bash
cd database

docker compose up -d --build

chmod +x init-db.sh

./init-db.sh

cd ../
```

### Important: Maven Toolchains (ensure JDK 17 is used)
The project is compiled and tested with JDK 17. If you have newer JDKs installed, configure Maven Toolchains so Maven automatically uses JDK 17.

1) Install JDK 17 (see SETUP.md) and note its path.
2) Create or update ~/.m2/toolchains.xml:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<toolchains xmlns="http://maven.apache.org/TOOLCHAINS/1.1.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/TOOLCHAINS/1.1.0 https://maven.apache.org/xsd/toolchains-1.1.0.xsd">
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>17</version>
      <vendor>any</vendor>
    </provides>
    <configuration>
      <jdkHome>/path/to/your/jdk-17</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
```

Examples:
- macOS (Homebrew, Apple Silicon): /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
- macOS (Homebrew, Intel): /usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
- Linux: /usr/lib/jvm/java-17-openjdk or /usr/lib/jvm/temurin-17-jdk
- Windows: C:\\Program Files\\Eclipse Adoptium\\jdk-17\\

Verify: mvn -v should show Toolchains and JDK 17 in use.

### Generate jOOQ classes

```bash
mvn clean generate-sources
```

## Building the Project

```bash
mvn clean package
```

## Running the Application (Docker Tomcat)

```bash
./run-app.sh
```

- App base URL: http://localhost:8020/org-data-export-service

## API Documentation

### Endpoint
```
GET /api/v1/export/organization-data
```

### Query Parameters

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| orgUnitId | Integer | No | — | Export a specific organizational unit only |
| includeSubUnits | Boolean | No | false | Include child organizational units recursively |
| activeOnly | Boolean | No | true | Export only active employees and org units |

### Response

- Content-Type: application/zip
- Filename: org_export_YYYYMMDD_HHmmss.zip
- HTTP Status:
  - 200 — Success
  - 404 — Organization unit not found
  - 500 — Server error

### Example Requests

Docker/Tomcat (8020):

```bash
# Export all organizational units
curl -fS -O -J "http://localhost:8020/org-data-export-service/api/v1/export/organization-data"

# Export a specific org unit
curl -fS -O -J "http://localhost:8020/org-data-export-service/api/v1/export/organization-data?orgUnitId=2"

# Export with sub-units included
curl -fS -O -J "http://localhost:8020/org-data-export-service/api/v1/export/organization-data?orgUnitId=2&includeSubUnits=true"

# Include inactive records
curl -fS -O -J "http://localhost:8020/org-data-export-service/api/v1/export/organization-data?activeOnly=false"
```

Tip: -O saves to a file and -J uses the server-provided filename. Add -D to curl to see response headers.


## Running Tests

```bash
mvn test
```