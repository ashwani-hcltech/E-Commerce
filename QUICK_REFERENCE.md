# 🚀 SonarQube Analysis - Quick Reference Card

## ONE-PAGE QUICK START

### 5-MINUTE CHECKLIST
- [ ] SonarQube running (http://localhost:9000 or https://sonarcloud.io)
- [ ] Token generated and copied
- [ ] Java 17+ installed
- [ ] In project directory

### 3 COMMANDS TO RUN ANALYSIS

**EASIEST - Batch Script**
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend
./run-sonarqube-analysis.bat
```

**RECOMMENDED - Environment Variables**
```powershell
$env:SONAR_TOKEN = "your_token"
$env:SONAR_HOST_URL = "http://localhost:9000"
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend
.\mvnw.cmd clean verify sonar:sonar
```

**MANUAL - All in Command**
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend
.\mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend ^
    -Dsonar.host.url=http://localhost:9000 ^
    -Dsonar.login=YOUR_TOKEN
```

### VIEW RESULTS
```
Local: http://localhost:9000/dashboard?id=ecommerce-backend
Cloud: https://sonarcloud.io/dashboard?id=ecommerce-backend
```

### WHAT YOU'LL SEE
✓ 137 Tests
✓ Code Coverage %
✓ Bugs (if any)
✓ Vulnerabilities (if any)
✓ Code Smells
✓ Quality Rating (A-E)

### TIME ESTIMATE
⏱️ First Run: 10-15 minutes
⏱️ Subsequent: 3-5 minutes

### GET TOKEN (5 minutes)
SonarCloud: https://sonarcloud.io → Account → Security
Local SonarQube: http://localhost:9000 → Admin → Security → Users

---

## QUICK TROUBLESHOOTING

| Issue | Solution |
|-------|----------|
| Can't connect | Check SonarQube is running |
| Auth failed | Verify SONAR_TOKEN is set |
| Build fails | Run: .\mvnw.cmd clean compile |
| No tests | Run: .\mvnw.cmd clean test |

See SONARQUBE_TROUBLESHOOTING.md for details.

---

## FILES AVAILABLE

| File | Purpose |
|------|---------|
| EXECUTE_SONARQUBE_ANALYSIS.md | Full guide (READ THIS!) |
| SONARQUBE_QUICK_START.md | Quick reference |
| SONARQUBE_TROUBLESHOOTING.md | Problem solving |
| run-sonarqube-analysis.bat | Automated script |

---

## PROJECT INFO

- **Key**: ecommerce-backend
- **Tests**: 137 (all passing)
- **Coverage Tool**: JaCoCo
- **Java**: 17
- **Organization**: Spring Boot 3.5.4

---

## ✅ READY!

Your project is configured. Choose a method above and run! 🚀

**Recommended**: Use batch script (METHOD 1) - simplest!

---

**Created**: February 16, 2026 | **Status**: READY TO RUN

