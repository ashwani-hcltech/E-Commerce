# Quick Start Guide: Upload to SonarQube

## 🚀 Quick Steps (5 minutes)

### Step 1: Get Your SonarQube Token

#### For SonarCloud (Cloud - Recommended for beginners):
1. Go to https://sonarcloud.io
2. Sign up with GitHub/GitLab/Bitbucket account
3. Create a new organization
4. Click on your avatar → Account → Security
5. Generate a new token and copy it

#### For Local SonarQube:
1. Ensure SonarQube is running at http://localhost:9000
2. Login with admin/admin (default credentials)
3. Go to Administration → Security → Users
4. Click on your user or create new one
5. Generate authentication token
6. Copy the token

---

### Step 2: Set Environment Variable (One-time setup)

#### Windows PowerShell:
```powershell
# Set environment variable (temporary - current session only)
$env:SONAR_TOKEN = "your_token_here"
$env:SONAR_HOST_URL = "http://localhost:9000"  # or https://sonarcloud.io

# Verify
echo $env:SONAR_TOKEN
echo $env:SONAR_HOST_URL

# To set permanently:
# Search "Environment Variables" in Windows
# New User Variable: SONAR_TOKEN = your_token
# New User Variable: SONAR_HOST_URL = http://localhost:9000
```

#### Windows Command Prompt:
```cmd
set SONAR_TOKEN=your_token_here
set SONAR_HOST_URL=http://localhost:9000
```

---

### Step 3: Run Analysis

#### Option A: Using Provided Batch Script (Easiest)
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend
run-sonarqube-analysis.bat
```

#### Option B: Using Maven Command

**For Local SonarQube:**
```bash
cd C:\Users\ashwani.upadhyay\Downloads\E-Commerce-Backend

mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend ^
    -Dsonar.host.url=http://localhost:9000 ^
    -Dsonar.login=your_token_here
```

**For SonarCloud:**
```bash
mvnw.cmd clean verify sonar:sonar ^
    -Dsonar.projectKey=ecommerce-backend ^
    -Dsonar.organization=your-org ^
    -Dsonar.host.url=https://sonarcloud.io ^
    -Dsonar.login=your_token_here
```

---

### Step 4: View Results

After analysis completes, open:

- **Local SonarQube:** http://localhost:9000/dashboard?id=ecommerce-backend
- **SonarCloud:** https://sonarcloud.io/dashboard?id=ecommerce-backend

---

## 📊 What You'll See in SonarQube

### Code Quality Metrics:

1. **Reliability**: Bugs and potential runtime issues
2. **Security**: Vulnerabilities and security hotspots  
3. **Maintainability**: Code smells and technical debt
4. **Coverage**: Test coverage percentage
5. **Duplications**: Duplicate code blocks

### For Your Project:

You'll see analysis of:
- ✅ 137 unit tests created
- ✅ Controller implementations
- ✅ Service implementations
- ✅ Configuration classes
- ✅ Kafka integration
- ✅ Security configuration

---

## 🔧 Troubleshooting

### Issue: "Cannot connect to server"
```
Error: SonarQube server not found at http://localhost:9000
```
**Solution:**
- Check if SonarQube is running
- For Cloud: Use https://sonarcloud.io
- Verify SONAR_HOST_URL environment variable

### Issue: "Authentication failed"
```
Error: Unauthorized - Invalid or revoked token
```
**Solution:**
- Generate a new token
- Verify SONAR_TOKEN is correctly set
- Make sure token hasn't expired

### Issue: "No tests found"
```
Warning: No test execution information found
```
**Solution:**
- Run: `mvnw.cmd clean test` first
- Ensure tests are in `src/test/java`
- Check jacoco report: `target/site/jacoco/jacoco.xml`

### Issue: "Build fails"
```
ERROR: Build failure - compilation error
```
**Solution:**
- Run: `mvnw.cmd clean compile` to check for errors
- Ensure Java 17 is installed
- Check test files are properly formatted

---

## 📝 Advanced Configuration

### Ignore Certain Files:
Edit `sonar-project.properties`:
```properties
sonar.exclusions=**/target/**,**/generated/**,**/test/**
```

### Set Quality Gate:
In SonarQube UI → Projects → Your Project → Quality Gate

### Custom Rules:
Administration → Rules → Create custom rule

### Issue Resolution:
1. View issue in dashboard
2. Click "Resolve"
3. Choose resolution type:
   - False Positive
   - Won't Fix
   - Fixed

---

## 📚 Useful Links

- **SonarQube Docs**: https://docs.sonarqube.org/
- **SonarCloud**: https://sonarcloud.io
- **Java Quality**: https://rules.sonarsource.com/java
- **Maven Integration**: https://docs.sonarqube.org/latest/analyzing-source-code/scanners/sonarscanner-for-maven/

---

## ✅ Success Checklist

- [ ] SonarQube/SonarCloud account created
- [ ] Authentication token generated and copied
- [ ] Environment variables set (SONAR_TOKEN, SONAR_HOST_URL)
- [ ] Project built successfully (`mvnw clean verify`)
- [ ] Analysis script executed successfully
- [ ] Results visible in SonarQube dashboard
- [ ] All 137 tests show in analysis

---

## 🎯 Next Steps After First Upload

1. **Review Dashboard**: Check metrics and identify improvement areas
2. **Set Quality Gates**: Define minimum standards
3. **Fix Critical Issues**: Address security and bug issues first
4. **Track Progress**: Run analysis regularly (daily/weekly)
5. **Integrate with CI/CD**: Automate analysis in your pipeline

---

**Estimated Time**: 15-20 minutes for first setup
**Subsequent Runs**: 3-5 minutes

Need help? Check SONARQUBE_SETUP.md for detailed documentation.

