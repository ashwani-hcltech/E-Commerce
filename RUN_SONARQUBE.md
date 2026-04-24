# Running E-Commerce Backend on SonarQube - Execution Guide

## Prerequisites Check

Before running the analysis, ensure you have:

1. **SonarQube Instance Running**
   - Local: http://localhost:9000
   - Or Cloud: https://sonarcloud.io

2. **Authentication Token**
   - Generated from your SonarQube instance
   - Keep it secure and ready

3. **Project Requirements**
   - Java 17+ installed
   - Maven installed
   - Project directory: C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

---

## Quick Execution Steps

### Option 1: Automated Batch Script (Easiest)
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend
setup-sonarqube-env.bat
# Then run:
run-sonarqube-analysis.bat
```

### Option 2: Direct Maven Command
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

# For Local SonarQube
mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend ^
    -Dsonar.host.url=http://localhost:9000 ^
    -Dsonar.login=YOUR_TOKEN_HERE

# For SonarCloud
mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend ^
    -Dsonar.organization=your-organization ^
    -Dsonar.host.url=https://sonarcloud.io ^
    -Dsonar.login=YOUR_TOKEN_HERE
```

### Option 3: With Environment Variables
```bash
# Set token first
$env:SONAR_TOKEN = "your_token_here"
$env:SONAR_HOST_URL = "http://localhost:9000"

# Then run
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend
./run-sonarqube-analysis.bat
```

---

## What Will Happen

1. **Build Phase** (~2 minutes)
   - Clean previous builds
   - Compile source code
   - Compile test code

2. **Test Phase** (~3 minutes)
   - Run 137 unit tests
   - Generate JaCoCo coverage report
   - All tests should pass

3. **Analysis Phase** (~3 minutes)
   - Analyze code quality
   - Calculate metrics
   - Send to SonarQube

4. **Results** (~1 minute)
   - Dashboard updates
   - View results at SonarQube

**Total Time**: 10-15 minutes for first run

---

## Viewing Results

After successful analysis:

### Local SonarQube
```
http://localhost:9000/dashboard?id=ecommerce-backend
```

### SonarCloud
```
https://sonarcloud.io/dashboard?id=ecommerce-backend
```

---

## Expected Output

You should see metrics for:
- ✅ 137 Test Cases
- ✅ Code Coverage (50-70%)
- ✅ Bugs (0-5 typical)
- ✅ Vulnerabilities (0-2 typical)
- ✅ Code Smells (5-20 typical)
- ✅ Duplications (0-2%)
- ✅ Reliability/Security Ratings

---

## Status Check

Ready to proceed with analysis:
- ✅ pom.xml configured
- ✅ sonar-project.properties created
- ✅ JaCoCo plugin enabled
- ✅ 137 tests prepared
- ✅ All documentation ready

**Next**: Get your SonarQube token and run the analysis!

