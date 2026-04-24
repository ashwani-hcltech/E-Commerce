# SonarQube Troubleshooting & Checklist

## ✅ Pre-Flight Checklist

Before running SonarQube analysis, verify:

### System Requirements
- [ ] Java 17 or higher installed
  ```bash
  java -version
  ```
- [ ] Maven installed and in PATH
  ```bash
  mvnw --version
  ```
- [ ] Internet connection available
- [ ] 2GB+ free disk space

### Project Status
- [ ] Project compiles without errors
  ```bash
  mvnw clean compile
  ```
- [ ] All tests pass (137 tests)
  ```bash
  mvnw test
  ```
- [ ] No uncommitted changes (optional)
  ```bash
  git status
  ```

### SonarQube Setup
- [ ] SonarQube server is running
  - Local: http://localhost:9000
  - Cloud: https://sonarcloud.io
- [ ] Authentication token generated
- [ ] Token copied and saved securely
- [ ] Environment variable set (if using script)
  ```bash
  $env:SONAR_TOKEN = "your_token"
  ```

---

## 🔍 Common Issues & Solutions

### Issue 1: "Maven not found or not in PATH"

**Error Message**:
```
'mvn' is not recognized as an internal or external command
```

**Solutions**:
1. Use the wrapper instead:
   ```bash
   mvnw clean verify sonar:sonar -Dsonar.login=token
   ```

2. Or add Maven to PATH:
   - Find Maven installation: `C:\Program Files\Apache\maven`
   - Add to Windows PATH via Environment Variables
   - Restart terminal and try again

**Verification**:
```bash
mvnw --version  # Should show Maven version
```

---

### Issue 2: "Cannot connect to SonarQube server"

**Error Message**:
```
SonarQubeServerException: Fail to download the plugins index
HTTP 404 - NOT FOUND
Cannot GET http://localhost:9000/api/plugins/index
```

**Solutions**:

1. **Check if server is running** (Local):
   - Navigate to http://localhost:9000
   - If blank page, server isn't running
   - Start SonarQube service

2. **Verify server URL**:
   ```bash
   # Correct URLs:
   # Local: http://localhost:9000 (NOT https)
   # Cloud: https://sonarcloud.io (HTTPS required)
   
   # Wrong URL examples:
   # ❌ http://localhost:9090 (wrong port)
   # ❌ https://localhost:9000 (SSL on local)
   # ❌ sonarcloud.io (missing https://)
   ```

3. **Check network connection**:
   ```bash
   ping localhost        # For local
   ping sonarcloud.io    # For cloud
   ```

**Verification**:
```bash
# Test connection with curl
curl -u admin:admin http://localhost:9000/api/system/status
# Should return: {"status":"UP"}
```

---

### Issue 3: "Authentication failed - Invalid token"

**Error Message**:
```
SonarQubeServerException: Insufficient privileges
HTTP 403 - FORBIDDEN
Invalid or revoked token
```

**Solutions**:

1. **Regenerate token**:
   - Local: Administration → Security → Users → Generate
   - Cloud: Account → Security → Generate
   - Copy immediately (not shown again)

2. **Verify token is set**:
   ```bash
   # Check if environment variable exists
   echo $env:SONAR_TOKEN
   
   # If empty, set it:
   $env:SONAR_TOKEN = "your_new_token"
   ```

3. **Check token expiry**:
   - Most tokens don't expire
   - If revoked, generate new one
   - Ensure token hasn't been deleted

4. **Use correct login method**:
   ```bash
   # Correct formats:
   -Dsonar.login=your_token
   -Dsonar.login=admin:password  # If using username/password
   
   # NOT:
   # -Dsonar.login="token"  (quotes wrong)
   # -Dsonar.token=...      (wrong parameter)
   ```

**Verification**:
```bash
# Test with verbose output
mvnw sonar:sonar -Dsonar.verbose=true -Dsonar.login=your_token
```

---

### Issue 4: "No coverage data found"

**Error Message**:
```
WARNING: The file 'target/site/jacoco/jacoco.xml' doesn't exist, skipping
```

**Solutions**:

1. **Generate coverage report**:
   ```bash
   mvnw clean test jacoco:report
   ```

2. **Verify report exists**:
   ```bash
   # Check if file exists
   ls target/site/jacoco/jacoco.xml  # Linux/Mac
   dir target\site\jacoco\jacoco.xml # Windows
   ```

3. **Ensure JaCoCo plugin is in pom.xml**:
   ```xml
   <plugin>
       <groupId>org.jacoco</groupId>
       <artifactId>jacoco-maven-plugin</artifactId>
       <version>0.8.8</version>
       <!-- Must have executions configured -->
   </plugin>
   ```

4. **Run full analysis with coverage**:
   ```bash
   mvnw clean verify sonar:sonar ^
       -Dsonar.login=your_token
   ```

**Verification**:
```bash
# Check JaCoCo report
mvnw jacoco:report

# Verify output
# target/site/jacoco/index.html (open in browser)
```

---

### Issue 5: "Build fails during analysis"

**Error Message**:
```
ERROR: COMPILATION ERROR
[ERROR] FATAL ERROR: could not create the Java Virtual Machine.
```

**Solutions**:

1. **Check compilation**:
   ```bash
   mvnw clean compile
   ```

2. **Check for test failures**:
   ```bash
   mvnw clean test
   ```

3. **Increase memory**:
   ```bash
   # Windows
   set MAVEN_OPTS=-Xmx1024m
   
   # Linux/Mac
   export MAVEN_OPTS=-Xmx1024m
   ```

4. **Skip tests if needed** (not recommended):
   ```bash
   mvnw clean verify sonar:sonar -DskipTests ^
       -Dsonar.login=token
   ```

**Verification**:
```bash
# Test step by step
mvnw clean
mvnw compile
mvnw test
mvnw verify
```

---

### Issue 6: "Project key already exists"

**Error Message**:
```
SonarQubeServerException: Reusing the same project key
Project 'ecommerce-backend' is already configured
```

**Solutions**:

1. **For first run**, this is normal - ignore it

2. **To reconfigure project**:
   - Delete old project in SonarQube UI
   - Or use different project key:
   ```bash
   -Dsonar.projectKey=ecommerce-backend-v2
   ```

3. **To keep same key**:
   - Analysis will update existing project (normal behavior)
   - Just run again

---

### Issue 7: "Timeout waiting for server"

**Error Message**:
```
TimeoutException: Timed out waiting for a node assignment
Timed out waiting to get existing topics
```

**Solutions**:

1. **Increase timeout**:
   ```bash
   -Dsonar.ws.timeout=60000  # 60 seconds
   ```

2. **Check server performance**:
   - Server might be processing other analysis
   - Wait and try again later
   - Check server resources (RAM, disk)

3. **Use separate analysis machine**:
   - Local analysis then upload
   - Cloud analysis for faster processing

**Verification**:
```bash
# Check server status
curl http://localhost:9000/api/system/status

# Should show: {"status":"UP"}
```

---

### Issue 8: "Cannot find test binaries"

**Error Message**:
```
WARN: The directory 'target/test-classes' doesn't exist
```

**Solutions**:

1. **Run tests first**:
   ```bash
   mvnw clean test
   ```

2. **Verify paths in pom.xml**:
   ```xml
   <sonar.java.binaries>target/classes</sonar.java.binaries>
   <sonar.java.test.binaries>target/test-classes</sonar.java.test.binaries>
   ```

3. **Run full analysis**:
   ```bash
   mvnw clean verify sonar:sonar
   ```

---

## 🔧 Debugging Tips

### Enable Verbose Output:
```bash
mvnw sonar:sonar -Dsonar.verbose=true
```

### Check Environment:
```bash
# Verify all settings
mvnw sonar:sonar -Dsonar.debug=true
```

### Review Logs:
```bash
# SonarQube Server logs (Local)
# C:\Program Files\SonarQube\logs\sonar.log

# Maven logs (current directory)
# .m2/settings.xml configuration
```

### Test Connectivity:
```bash
# Test SonarQube server
curl -u admin:admin http://localhost:9000/api/system/status

# Test token
curl -u your_token: http://localhost:9000/api/user_tokens/validate
```

---

## 📋 Analysis Execution Checklist

### Before Running:
- [ ] `mvnw clean` - Clean build artifacts
- [ ] `mvnw compile` - Verify compilation
- [ ] `mvnw test` - Run all tests
- [ ] Check `SONAR_TOKEN` environment variable
- [ ] Check `SONAR_HOST_URL` if needed

### Running Analysis:
- [ ] Use correct script/command
- [ ] Monitor for errors
- [ ] Note any warnings
- [ ] Wait for completion

### After Analysis:
- [ ] Check dashboard loads
- [ ] Verify all metrics appear
- [ ] Review code issues
- [ ] Note any problems

---

## ✨ Performance Optimization

### First Run (Baseline):
- Expected time: 10-15 minutes
- Includes full build + test + analysis

### Subsequent Runs:
- Use incremental build: 3-5 minutes
- Only if sources changed

### Skip Tests (if needed):
```bash
mvnw clean verify -DskipTests sonar:sonar
```

### Skip Coverage:
```bash
# Not recommended, but possible
mvnw clean verify -Dskip.jacoco=true sonar:sonar
```

---

## 📞 Getting More Help

### SonarQube Documentation:
- https://docs.sonarqube.org/latest/

### SonarCloud:
- https://sonarcloud.io/documentation

### Stack Overflow:
- Search: `sonarqube maven java`
- Tag: sonarqube

### GitHub Issues:
- Check project's .github folder
- Look for known issues

---

## 🎯 Success Indicators

After successful analysis, you should see:

✅ Analysis summary message:
```
[INFO] ANALYSIS SUCCESSFUL
[INFO] You can browse the results at: http://...
```

✅ In SonarQube Dashboard:
- Project name displayed
- Metrics calculated
- 137 tests reported
- Code coverage percentage shown
- Issues listed (if any)

✅ No critical errors:
- Compilation successful
- Tests passed
- No timeouts
- No authentication errors

---

## 🚀 Recovery Procedures

### If Analysis Failed:

1. **Check logs**:
   ```bash
   # Review .m2 logs or terminal output
   # Look for specific error message
   ```

2. **Try again**:
   ```bash
   # Clean and rebuild
   mvnw clean
   mvnw verify sonar:sonar
   ```

3. **Check documentation**:
   - Match error to "Common Issues" section
   - Follow solution steps

4. **Ask for help**:
   - Include full error message
   - Include command used
   - Include environment info (Java, Maven versions)

---

**Last Updated**: February 16, 2026
**Version**: 1.0
**Status**: Ready to Use

