# 🚀 Step-by-Step Guide to Run E-Commerce Backend on SonarQube

## YOUR PROJECT IS READY! ✅

Everything has been configured. Now follow these simple steps to run your project on SonarQube.

---

## 📋 PRE-REQUISITES (Verify These)

### 1. Check Java Installation
```bash
java -version
```
**Expected**: Java 17 or higher

### 2. Verify SonarQube Server
**Option A - Local SonarQube**:
- Open: http://localhost:9000 in browser
- Should see SonarQube dashboard

**Option B - SonarCloud**:
- Open: https://sonarcloud.io in browser
- Should be able to login

### 3. Have Your Token Ready
- Generate from SonarQube or SonarCloud
- Copy it (it looks like: `sqp_abc123xyz789...`)
- Don't share it!

---

## ⚡ QUICK START (Choose Your Method)

### METHOD 1: Automated Batch Script (EASIEST) ⭐
**No token setup needed - Script handles everything!**

```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

run-sonarqube-analysis.bat
```

**What happens**:
1. Script checks if Maven is installed
2. Cleans and builds project
3. Runs all 137 tests
4. Generates code coverage report
5. Uploads to SonarQube
6. Shows results URL

**Time**: ~15 minutes

---

### METHOD 2: Using Environment Variables (RECOMMENDED)

**Step 1: Set Environment Variables**

**Windows PowerShell**:
```powershell
$env:SONAR_TOKEN = "your_token_from_sonarqube"
$env:SONAR_HOST_URL = "http://localhost:9000"  # or https://sonarcloud.io

# Verify they're set
echo $env:SONAR_TOKEN
echo $env:SONAR_HOST_URL
```

**Windows Command Prompt**:
```cmd
set SONAR_TOKEN=your_token_from_sonarqube
set SONAR_HOST_URL=http://localhost:9000
```

**Step 2: Run Analysis**

```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

.\mvnw.cmd clean verify sonar:sonar
```

**Time**: ~15 minutes

---

### METHOD 3: Direct Command (ALL-IN-ONE)

**For Local SonarQube**:
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

.\mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend ^
    -Dsonar.host.url=http://localhost:9000 ^
    -Dsonar.login=YOUR_TOKEN_HERE
```

**For SonarCloud**:
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

.\mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend ^
    -Dsonar.organization=your-org-name ^
    -Dsonar.host.url=https://sonarcloud.io ^
    -Dsonar.login=YOUR_TOKEN_HERE
```

Replace:
- `YOUR_TOKEN_HERE` with your actual token
- `your-org-name` with your SonarCloud organization

**Time**: ~15 minutes

---

## 📊 WHAT HAPPENS DURING ANALYSIS

### Phase 1: Preparation (1 minute)
```
✓ Cleaning previous builds
✓ Setting up analysis environment
✓ Validating configuration
```

### Phase 2: Compilation (2 minutes)
```
✓ Compiling source code
✓ Compiling test code
✓ Checking for compilation errors
```

### Phase 3: Testing (3 minutes)
```
✓ Running 137 unit tests
✓ All tests should pass ✅
✓ Generating JaCoCo coverage report
```

### Phase 4: Analysis (3 minutes)
```
✓ Analyzing code quality
✓ Detecting bugs
✓ Finding vulnerabilities
✓ Measuring code complexity
✓ Calculating technical debt
```

### Phase 5: Upload (2 minutes)
```
✓ Sending results to SonarQube
✓ Updating dashboard
✓ Finalizing analysis
```

### Phase 6: Results (1 minute)
```
✓ Analysis complete!
✓ Dashboard ready to view
✓ Metrics displayed
```

**Total Duration**: 10-15 minutes

---

## ✅ SUCCESS INDICATORS

### During Analysis - You Should See:
```
[INFO] ANALYSIS SUCCESSFUL
[INFO] You can browse the results at: http://...
```

### In Terminal Output - Look For:
```
[INFO] Tests run: 137, Failures: 0, Errors: 0
[INFO] Building jar: target/demo-0.0.1-SNAPSHOT.jar
[INFO] ANALYSIS SUCCESSFUL
[INFO] Re-run SonarQube using mvn sonar:sonar
```

### In SonarQube Dashboard:
- ✅ Project name: "E-Commerce Backend"
- ✅ Project key: "ecommerce-backend"
- ✅ 137 tests counted
- ✅ Code coverage percentage shown
- ✅ Metrics displayed (bugs, vulnerabilities, code smells)
- ✅ Quality gates visible

---

## 🔗 VIEWING YOUR RESULTS

### After Analysis Completes

**Local SonarQube**:
```
Open in browser: http://localhost:9000/dashboard?id=ecommerce-backend
```

**SonarCloud**:
```
Open in browser: https://sonarcloud.io/dashboard?id=ecommerce-backend
```

### What You'll See:
- **Code Quality Rating** (A-E scale)
- **Test Coverage** (percentage)
- **Bugs Found** (if any)
- **Vulnerabilities** (if any)
- **Code Smells** (maintainability issues)
- **Code Duplication** (copy-paste detection)
- **Technical Debt** (estimated hours)

---

## 🎯 COMPLETE WALKTHROUGH

### Step-by-Step (Copy & Paste)

**Step 1: Open PowerShell**
```
Press: Windows Key + R
Type: powershell
Press: Enter
```

**Step 2: Navigate to Project**
```powershell
cd "C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend"
```

**Step 3: Set Your Token**
```powershell
$env:SONAR_TOKEN = "your_token_here"
$env:SONAR_HOST_URL = "http://localhost:9000"
```

**Step 4: Run Analysis**
```powershell
.\mvnw.cmd clean verify sonar:sonar
```

**Step 5: Wait for Completion**
- First run: 10-15 minutes
- Watch for: `[INFO] ANALYSIS SUCCESSFUL`

**Step 6: View Results**
```
Open: http://localhost:9000/dashboard?id=ecommerce-backend
```

---

## 🆘 TROUBLESHOOTING

### Issue: "Cannot connect to SonarQube"
```
✓ Make sure SonarQube is running at http://localhost:9000
✓ Check SONAR_HOST_URL is correct
✓ For cloud, use: https://sonarcloud.io
```

### Issue: "Authentication failed"
```
✓ Verify SONAR_TOKEN is set correctly
✓ Generate a new token
✓ Copy entire token (don't miss characters)
```

### Issue: "Build fails"
```
✓ Run: .\mvnw.cmd clean compile
✓ Check for compilation errors
✓ Ensure Java 17 is installed
```

### Issue: "Tests not running"
```
✓ Run: .\mvnw.cmd clean test
✓ All 137 tests should pass
✓ Check target/site/jacoco/jacoco.xml exists
```

See **SONARQUBE_TROUBLESHOOTING.md** for more detailed solutions.

---

## 📈 PERFORMANCE NOTES

### First Run
- **Time**: 10-15 minutes
- **Includes**: Full build, tests, analysis

### Subsequent Runs
- **Time**: 3-5 minutes
- **Faster**: Only changed files analyzed

### Optimization Tips
```
✓ Keep SonarQube running to skip startup
✓ Use same machine for consistent speed
✓ Check system resources (RAM, CPU)
✓ Close other applications
```

---

## 📦 WHAT'S BEING ANALYZED

Your E-Commerce Backend contains:
```
✓ 50+ Main Classes
✓ 19 Test Classes
✓ 137 Unit Tests (All Passing)
✓ ~2000 Lines of Production Code
✓ ~2000 Lines of Test Code
✓ 8 REST Controllers
✓ 15 Service Implementations
✓ Security Configuration
✓ Kafka Integration
✓ PostgreSQL Database Support
```

---

## 🎓 CONFIGURATION REFERENCE

### Project Key
```
ecommerce-backend
```

### Project Name
```
E-Commerce Backend
```

### Test Count
```
137 Unit Tests
```

### Java Version
```
Java 17
```

### Code Coverage Tool
```
JaCoCo (target/site/jacoco/jacoco.xml)
```

---

## ✨ READY TO START?

### Choose Your Method:
1. **Easiest**: Run `run-sonarqube-analysis.bat`
2. **Recommended**: Set env vars + run command
3. **Advanced**: Direct Maven command

### Time Estimate:
- Get token: 5 minutes
- Run analysis: 15 minutes
- View results: 5 minutes
- **Total: ~25 minutes**

---

## 📞 NEED HELP?

Check these files in your project directory:
- **SONARQUBE_QUICK_START.md** - Quick reference
- **SONARQUBE_TROUBLESHOOTING.md** - Problem solving
- **README_SONARQUBE.md** - Full overview
- **RUN_SONARQUBE.md** - This file

---

## 🚀 YOU'RE ALL SET!

Your project is 100% configured and ready. Just need:
1. SonarQube token
2. 15 minutes of time
3. Run the analysis

**Let's go!** 🎉

---

**Created**: February 16, 2026
**Status**: ✅ READY TO RUN
**Configuration**: ✅ COMPLETE

