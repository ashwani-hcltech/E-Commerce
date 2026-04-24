# SonarQube Project Key Reference

## Project Key: `ecommerce-backend`

This is the unique identifier for your E-Commerce Backend project in SonarQube.

---

## 🔑 Key Details

| Property | Value |
|----------|-------|
| **Project Key** | `ecommerce-backend` |
| **Project Name** | E-Commerce Backend |
| **Project Version** | 0.0.1-SNAPSHOT |
| **Description** | Spring Boot E-Commerce Backend Application |

---

## 📍 Where This Key Is Used

### 1. In pom.xml (Maven Configuration)
```xml
<sonar.projectKey>ecommerce-backend</sonar.projectKey>
```

### 2. In sonar-project.properties (Scanner Configuration)
```properties
sonar.projectKey=ecommerce-backend
```

### 3. In Maven Commands
```bash
mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend
```

### 4. In SonarQube Dashboard
- **Local URL**: `http://localhost:9000/dashboard?id=ecommerce-backend`
- **Cloud URL**: `https://sonarcloud.io/dashboard?id=ecommerce-backend`

---

## 🚀 How to Use This Key

### When Running Analysis
```bash
# The key is already configured, but you can also specify it:
mvnw.cmd clean verify sonar:sonar \
    -Dsonar.projectKey=ecommerce-backend \
    -Dsonar.login=YOUR_TOKEN
```

### When Viewing Results
After analysis completes, view results at:
```
Local: http://localhost:9000/dashboard?id=ecommerce-backend
Cloud: https://sonarcloud.io/dashboard?id=ecommerce-backend
```

### When Creating Quality Gates
The project key is used to associate quality gates:
```
Project: ecommerce-backend
Quality Gate: Default/Custom
```

---

## ✅ Verification

The project key `ecommerce-backend` is already configured in:
- ✅ **pom.xml** - Maven configuration
- ✅ **sonar-project.properties** - Scanner configuration
- ✅ **Documentation files** - All references updated

**Status**: Ready to use in SonarQube analysis

---

## 📝 Related Configuration

### Project Name
```
E-Commerce Backend
```

### Project Version
```
0.0.1-SNAPSHOT
```

### Java Version
```
Java 17
```

### Source Paths
```
Main: src/main
Test: src/test
Binaries: target/classes
Test Binaries: target/test-classes
```

### Code Coverage
```
JaCoCo Report: target/site/jacoco/jacoco.xml
```

---

## 🎯 Quick Commands Using Project Key

### List Project Details
```bash
curl -u admin:admin \
  http://localhost:9000/api/projects/index?key=ecommerce-backend
```

### View Dashboard
```bash
# Open in browser:
http://localhost:9000/dashboard?id=ecommerce-backend
```

### Check Project Status
```bash
curl -u admin:admin \
  http://localhost:9000/api/ce/activity?projectKey=ecommerce-backend
```

---

## 📌 Important Notes

1. **Key Format**: Use lowercase with hyphens (no spaces or special characters)
2. **Uniqueness**: Must be unique within your SonarQube instance
3. **Case Sensitive**: `ecommerce-backend` ≠ `Ecommerce-Backend`
4. **Immutable**: Once created, the key cannot be changed (without recreating)
5. **No Spaces**: Use hyphens instead of spaces

---

## 🔄 Related Configuration

### SonarQube Properties
- `sonar.projectKey` = `ecommerce-backend`
- `sonar.projectName` = `E-Commerce Backend`
- `sonar.projectVersion` = `0.0.1-SNAPSHOT`

### Maven Properties
```xml
<sonar.projectKey>ecommerce-backend</sonar.projectKey>
```

### Command Line Parameter
```bash
-Dsonar.projectKey=ecommerce-backend
```

---

## 📖 Reference Files

These files contain the project key configuration:

1. **pom.xml** (Line 32)
   ```xml
   <sonar.projectKey>ecommerce-backend</sonar.projectKey>
   ```

2. **sonar-project.properties** (Line 5)
   ```properties
   sonar.projectKey=ecommerce-backend
   ```

3. **Documentation**
   - SONARQUBE_QUICK_START.md
   - SONARQUBE_SETUP.md
   - README_SONARQUBE.md

---

## ✨ Use This Key For

✅ Creating dashboards
✅ Setting quality gates
✅ Running analysis
✅ Viewing reports
✅ API calls
✅ CI/CD integration
✅ Project management

---

**Project Key**: `ecommerce-backend`
**Status**: ✅ Active & Ready
**Created**: February 16, 2026

