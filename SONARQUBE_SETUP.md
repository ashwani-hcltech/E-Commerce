# SonarQube Configuration for E-Commerce Backend

## Prerequisites

Before uploading to SonarQube, ensure you have:

1. **SonarQube Server Running**
   - Local: http://localhost:9000 (default)
   - Cloud: https://sonarcloud.io

2. **SonarScanner Installed**
   - Download from: https://docs.sonarqube.org/latest/analyzing-source-code/scanners/sonarscanner/

3. **Project Key & Token**
   - Create a project in SonarQube
   - Generate authentication token

## Setup Instructions

### Option 1: Using Maven (Recommended for Java Projects)

#### Step 1: Add SonarQube Plugin to pom.xml

The plugin is already configured in your `pom.xml`. Verify it exists:

```xml
<properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <sonar.projectKey>ecommerce-backend</sonar.projectKey>
    <sonar.projectName>E-Commerce Backend</sonar.projectName>
    <sonar.sources>src/main</sonar.sources>
    <sonar.tests>src/test</sonar.tests>
    <sonar.exclusions>**/target/**</sonar.exclusions>
</properties>
```

#### Step 2: Run SonarQube Analysis with Maven

**For Local SonarQube:**
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

# Build and run analysis
mvnw.cmd clean verify sonar:sonar -Dsonar.login=your_token_here
```

**For SonarCloud:**
```bash
mvnw.cmd clean verify sonar:sonar \
  -Dsonar.projectKey=ecommerce-backend \
  -Dsonar.organization=your-org \
  -Dsonar.host.url=https://sonarcloud.io \
  -Dsonar.login=your_token_here
```

### Option 2: Using SonarScanner CLI

#### Step 1: Download SonarScanner

- Windows: Download from https://docs.sonarqube.org/latest/analyzing-source-code/scanners/sonarscanner/
- Add to PATH

#### Step 2: Create sonar-project.properties

Create this file in your project root:

```properties
sonar.projectKey=ecommerce-backend
sonar.projectName=E-Commerce Backend
sonar.projectVersion=0.0.1-SNAPSHOT
sonar.sources=src/main
sonar.tests=src/test
sonar.exclusions=**/target/**,**/node_modules/**
sonar.java.binaries=target/classes
sonar.java.test.binaries=target/test-classes
sonar.java.source=17
sonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
```

#### Step 3: Run SonarScanner

```bash
# Navigate to project root
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

# Run SonarScanner
sonar-scanner.bat ^
  -Dsonar.projectKey=ecommerce-backend ^
  -Dsonar.sources=. ^
  -Dsonar.host.url=http://localhost:9000 ^
  -Dsonar.login=your_token_here
```

## Getting Your SonarQube Token

### Local SonarQube:
1. Navigate to http://localhost:9000
2. Login with admin/admin (default)
3. Go to Administration → Security → Users
4. Click on your user account
5. Generate a new token

### SonarCloud:
1. Go to https://sonarcloud.io
2. Login or create an account
3. Go to Account → Security
4. Generate a new token

## Adding Code Coverage

To include test coverage in SonarQube analysis:

### Step 1: Add JaCoCo Plugin to pom.xml

Add to `<build><plugins>` section:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.8</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

### Step 2: Run with Coverage

```bash
mvnw.cmd clean test jacoco:report sonar:sonar -Dsonar.login=your_token_here
```

## GitHub Actions Integration (CI/CD)

Create `.github/workflows/sonarqube.yml`:

```yaml
name: SonarQube Analysis

on:
  push:
    branches:
      - main
      - develop
  pull_request:
    branches:
      - main

jobs:
  analyze:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
        with:
          fetch-depth: 0
      
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'adopt'
      
      - name: Build and analyze
        run: |
          mvn clean verify sonar:sonar \
            -Dsonar.projectKey=ecommerce-backend \
            -Dsonar.host.url=https://sonarcloud.io \
            -Dsonar.login=${{ secrets.SONAR_TOKEN }}
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
```

## Troubleshooting

### Issue: "No Java project found"
**Solution:** Ensure you're in the correct project directory and `pom.xml` exists.

### Issue: "Connection refused"
**Solution:** Check if SonarQube server is running:
```bash
# Local: http://localhost:9000
# Cloud: https://sonarcloud.io
```

### Issue: "Insufficient privileges"
**Solution:** Verify your authentication token is valid and has proper permissions.

### Issue: "Cannot find test binaries"
**Solution:** Run `mvn clean test` before SonarQube analysis.

## Expected Analysis Results

SonarQube will check for:

- ✅ Code Smells (maintainability issues)
- ✅ Bugs (potential runtime errors)
- ✅ Vulnerabilities (security issues)
- ✅ Code Duplication
- ✅ Test Coverage
- ✅ Code Complexity
- ✅ Hotspots (most critical areas)

## Next Steps

1. Generate your SonarQube token
2. Update the configuration with your token
3. Run the Maven command with SonarQube analysis
4. View results at SonarQube dashboard
5. Fix issues identified
6. Re-run analysis to track improvements

---

For more information, visit: https://docs.sonarqube.org/latest/

