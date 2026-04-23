# Dependencies and Setup

## Required Dependencies

### 1. SQLite JDBC Driver (Required for Database Features)

**Maven:**
```xml
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
    <version>3.41.2.2</version>
</dependency>
```

**Gradle:**
```gradle
implementation 'org.xerial:sqlite-jdbc:3.41.2.2'
```

**Manual Download:**
1. Download from: https://github.com/xerial/sqlite-jdbc/releases
2. Add JAR to classpath: `javac -cp sqlite-jdbc-3.41.2.2.jar:. CarRentalSim/**/*.java`

---

## Optional Dependencies (For Future Phases)

### 2. JavaFX (For GUI - Phase 5)

**Maven:**
```xml
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>20</version>
</dependency>
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-fxml</artifactId>
    <version>20</version>
</dependency>
```

**Installation:**
- Download JavaFX SDK from: https://openjfx.io/
- Set up module path in IDE or command line

### 3. JFreeChart (For Graphs - Phase 5)

**Maven:**
```xml
<dependency>
    <groupId>org.jfree</groupId>
    <artifactId>jfreechart</artifactId>
    <version>1.5.4</version>
</dependency>
```

---

## Setup Instructions

### Option 1: IntelliJ IDEA

1. **Add SQLite Dependency:**
   - Right-click project → Open Module Settings
   - Libraries → + → From Maven
   - Search: `org.xerial:sqlite-jdbc:3.41.2.2`
   - Apply

2. **Run Simulation:**
   - Open `Simulator.java`
   - Right-click → Run 'Simulator.main()'

### Option 2: Eclipse

1. **Add SQLite JAR:**
   - Download sqlite-jdbc-3.41.2.2.jar
   - Right-click project → Build Path → Add External Archives
   - Select downloaded JAR

2. **Run Simulation:**
   - Open `Simulator.java`
   - Run As → Java Application

### Option 3: Command Line

1. **Download SQLite JDBC:**
```bash
wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.41.2.2/sqlite-jdbc-3.41.2.2.jar
```

2. **Compile:**
```bash
javac -cp "sqlite-jdbc-3.41.2.2.jar:." src/CarRentalSim/**/*.java
```

3. **Run:**
```bash
java -cp "sqlite-jdbc-3.41.2.2.jar:src" CarRentalSim.Simulator
```

**Windows:**
```bash
javac -cp "sqlite-jdbc-3.41.2.2.jar;." src\CarRentalSim\**\*.java
java -cp "sqlite-jdbc-3.41.2.2.jar;src" CarRentalSim.Simulator
```

### Option 4: Maven Project

Create `pom.xml`:
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.carrental</groupId>
    <artifactId>car-rental-sim</artifactId>
    <version>1.0-SNAPSHOT</version>
    
    <properties>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
    </properties>
    
    <dependencies>
        <!-- Required for Database -->
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.41.2.2</version>
        </dependency>
        
        <!-- Optional: JUnit for testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.9.2</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <sourceDirectory>src</sourceDirectory>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.10.1</version>
            </plugin>
        </plugins>
    </build>
</project>
```

Then run:
```bash
mvn compile
mvn exec:java -Dexec.mainClass="CarRentalSim.Simulator"
```

### Option 5: Gradle Project

Create `build.gradle`:
```gradle
plugins {
    id 'java'
    id 'application'
}

group 'com.carrental'
version '1.0-SNAPSHOT'

sourceCompatibility = 11

repositories {
    mavenCentral()
}

dependencies {
    // Required for Database
    implementation 'org.xerial:sqlite-jdbc:3.41.2.2'
    
    // Optional: JUnit for testing
    testImplementation 'org.junit.jupiter:junit-jupiter:5.9.2'
}

application {
    mainClass = 'CarRentalSim.Simulator'
}

sourceSets {
    main {
        java {
            srcDirs = ['src']
        }
    }
}

test {
    useJUnitPlatform()
}
```

Then run:
```bash
gradle build
gradle run
```

---

## Verification

### Test Database Connection
```java
public static void testDatabase() {
    try {
        DatabaseManager db = DatabaseManager.getInstance("test.db");
        db.connect();
        db.initializeSchema();
        System.out.println("✅ Database working!");
        db.disconnect();
    } catch (Exception e) {
        System.out.println("❌ Database error: " + e.getMessage());
    }
}
```

### Test All Features
```java
public static void testFeatures() {
    // Test pricing
    PricingEngine engine = new PricingEngine(new BasePricingStrategy());
    System.out.println("✅ Pricing working!");
    
    // Test seasons
    DemandManager demand = new DemandManager();
    System.out.println("✅ Seasons: " + demand.getCurrentSeason(1).getSeasonName());
    
    // Test database
    testDatabase();
}
```

---

## Troubleshooting

### Issue: "ClassNotFoundException: org.sqlite.JDBC"
**Solution:** SQLite JDBC not in classpath
- Verify JAR is downloaded
- Check classpath includes JAR
- Restart IDE after adding dependency

### Issue: "Unable to open database file"
**Solution:** Permission or path issue
- Check write permissions in project directory
- Use absolute path: `DatabaseManager.getInstance("/full/path/to/db.db")`
- On Windows, escape backslashes: `"C:\\Users\\name\\rental.db"`

### Issue: "Database is locked"
**Solution:** Previous connection not closed
```java
// Always close connections
try {
    db.connect();
    // ... operations
} finally {
    db.disconnect();
}
```

### Issue: Slow compilation
**Solution:** Only compile changed files
```bash
# Compile specific package only
javac src/CarRentalSim/Database/*.java
```

### Issue: OutOfMemoryError
**Solution:** Increase JVM heap size
```bash
java -Xmx1024m -cp "sqlite-jdbc.jar:src" CarRentalSim.Simulator
```

---

## Minimum Requirements

| Component | Version |
|-----------|---------|
| Java | 11+ |
| SQLite JDBC | 3.30+ |
| Memory | 256MB |
| Disk Space | 10MB |

---

## Recommended IDE Settings

### IntelliJ IDEA
- File → Project Structure → Project SDK: Java 11+
- File → Settings → Build → Compiler → Build project automatically
- Run → Edit Configurations → VM options: `-Xmx512m`

### Eclipse
- Window → Preferences → Java → Installed JREs: Java 11+
- Window → Preferences → Java → Compiler → Compliance level: 11
- Run → Run Configurations → Arguments → VM arguments: `-Xmx512m`

### VS Code
Install extensions:
- Extension Pack for Java
- SQLite Viewer

Add to `.vscode/settings.json`:
```json
{
    "java.configuration.updateBuildConfiguration": "automatic",
    "java.project.referencedLibraries": [
        "lib/**/*.jar",
        "sqlite-jdbc-3.41.2.2.jar"
    ]
}
```

---

## Database Tools (Optional)

### SQLite Browser
- Download: https://sqlitebrowser.org/
- Open `car_rental.db` to view data visually
- Execute custom queries
- Export data to CSV

### Command-Line SQLite
```bash
# Install on macOS
brew install sqlite

# Install on Ubuntu/Debian
sudo apt-get install sqlite3

# Install on Windows
# Download from https://sqlite.org/download.html
```

Usage:
```bash
sqlite3 car_rental.db
.schema                    # View schema
SELECT * FROM simulations; # Query data
.quit                      # Exit
```

---

## CI/CD Setup (Optional)

### GitHub Actions
Create `.github/workflows/build.yml`:
```yaml
name: Build and Test

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    - name: Set up JDK 11
      uses: actions/setup-java@v2
      with:
        java-version: '11'
        distribution: 'adopt'
    
    - name: Download SQLite JDBC
      run: |
        wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.41.2.2/sqlite-jdbc-3.41.2.2.jar
    
    - name: Compile
      run: javac -cp "sqlite-jdbc-3.41.2.2.jar:." src/CarRentalSim/**/*.java
    
    - name: Run Simulation
      run: java -cp "sqlite-jdbc-3.41.2.2.jar:src" CarRentalSim.Simulator
```

---

## Docker Setup (Optional)

Create `Dockerfile`:
```dockerfile
FROM openjdk:11-jdk-slim

WORKDIR /app

# Copy source code
COPY src/ ./src/
COPY *.json ./

# Download SQLite JDBC
RUN apt-get update && \
    apt-get install -y wget && \
    wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.41.2.2/sqlite-jdbc-3.41.2.2.jar && \
    apt-get clean

# Compile
RUN javac -cp "sqlite-jdbc-3.41.2.2.jar:." src/CarRentalSim/**/*.java

# Run
CMD ["java", "-cp", "sqlite-jdbc-3.41.2.2.jar:src", "CarRentalSim.Simulator"]
```

Build and run:
```bash
docker build -t car-rental-sim .
docker run car-rental-sim
```

---

## Next Steps

1. ✅ Install SQLite JDBC driver
2. ✅ Verify installation with test
3. ✅ Run simulation with database enabled
4. ✅ View results in SQLite browser
5. ✅ Try different pricing strategies
6. ✅ Experiment with seasonal variations

---

## Support

If you encounter issues:
1. Check Java version: `java -version` (should be 11+)
2. Verify classpath includes SQLite JDBC
3. Review error messages carefully
4. Check file permissions
5. Consult `INTEGRATION_GUIDE.md` for usage examples

---

**Last Updated**: 2025  
**Compatible with**: Java 11+, SQLite 3.30+
