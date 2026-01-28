# 🧪 Testing & Deployment Guide

Complete guide for testing the LAN File Transfer application and deploying it to production.

## 📋 Pre-Deployment Checklist

- [ ] Java 21+ installed
- [ ] Maven 3.6+ installed  
- [ ] Port 8080 is available (or configured port)
- [ ] Disk space available for uploads
- [ ] Firewall allows port 8080
- [ ] Application builds without errors
- [ ] All tests pass

## 🚀 Deployment Options

### Option 1: Run from Source (Development)

```bash
cd /Users/p.raut/Git/FileTransfer
mvn spring-boot:run
```

**Pros:**
- Easy debugging
- Hot reload with devtools
- See logs in console

**Cons:**
- Requires Maven installed
- Not ideal for production

**Output:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_|\__, | / / / /
 =========|_|==============|___/=/_/_/_/

2026-01-27 20:50:00 - Started Main in 3.456 seconds (JVM running for 3.890)
```

### Option 2: Run JAR Directly (Production Recommended)

**Build the application:**
```bash
cd /Users/p.raut/Git/FileTransfer
mvn clean package -DskipTests
```

**Run the JAR:**
```bash
java -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

**Advanced JVM options:**
```bash
# With more memory
java -Xmx2G -Xms512M -jar target/FileTransfer-1.0-SNAPSHOT.jar

# With custom port (override application.yml)
java -jar target/FileTransfer-1.0-SNAPSHOT.jar --server.port=9000

# With custom uploads directory
java -jar target/FileTransfer-1.0-SNAPSHOT.jar --file.uploads.dir=/custom/path/uploads
```

### Option 3: Run as Background Service (macOS)

**Create a LaunchDaemon plist file:**

```bash
sudo nano /Library/LaunchDaemons/com.example.filetransfer.plist
```

**Paste this content:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>Label</key>
    <string>com.example.filetransfer</string>
    
    <key>ProgramArguments</key>
    <array>
        <string>/usr/libexec/java_home</string>
        <string>-v</string>
        <string>21</string>
        <string>--exec</string>
        <string>java</string>
        <string>-jar</string>
        <string>/Users/p.raut/Git/FileTransfer/target/FileTransfer-1.0-SNAPSHOT.jar</string>
    </array>
    
    <key>WorkingDirectory</key>
    <string>/Users/p.raut/Git/FileTransfer</string>
    
    <key>RunAtLoad</key>
    <true/>
    
    <key>KeepAlive</key>
    <true/>
    
    <key>StandardOutPath</key>
    <string>/var/log/filetransfer-out.log</string>
    
    <key>StandardErrorPath</key>
    <string>/var/log/filetransfer-err.log</string>
</dict>
</plist>
```

**Enable the service:**
```bash
sudo launchctl load /Library/LaunchDaemons/com.example.filetransfer.plist
```

**Check service status:**
```bash
sudo launchctl list | grep filetransfer
```

**Stop the service:**
```bash
sudo launchctl unload /Library/LaunchDaemons/com.example.filetransfer.plist
```

**View logs:**
```bash
tail -f /var/log/filetransfer-out.log
tail -f /var/log/filetransfer-err.log
```

### Option 4: Run as Nohup (Detached Process)

```bash
nohup java -jar target/FileTransfer-1.0-SNAPSHOT.jar > filetransfer.log 2>&1 &
```

**Get PID:**
```bash
ps aux | grep FileTransfer
```

**Stop the process:**
```bash
kill <PID>
```

---

## 🧪 Testing Guide

### 1. Unit Tests

Run all unit tests:
```bash
cd /Users/p.raut/Git/FileTransfer
mvn test
```

Run specific test class:
```bash
mvn test -Dtest=FileUtilTest
```

### 2. Integration Tests

The application includes basic health checks:

```bash
# Start the server first
java -jar target/FileTransfer-1.0-SNAPSHOT.jar &

# Wait for it to start
sleep 5

# Run integration tests
mvn verify
```

### 3. Manual API Testing with cURL

**Test 1: Health Check**
```bash
curl http://localhost:8080/api/health
# Expected: {"status":"UP",...}
```

**Test 2: Network Info**
```bash
curl http://localhost:8080/api/network-info
# Expected: {"localIp":"...", "hostname":"...",...}
```

**Test 3: List Files (empty)**
```bash
curl http://localhost:8080/api/files
# Expected: {"files":[],"count":0,...}
```

**Test 4: Upload a Test File**
```bash
# Create a test file
echo "Hello, World!" > test-file.txt

# Upload it
curl -X POST http://localhost:8080/api/upload \
  -F "files=@test-file.txt"
# Expected: {"uploadedFiles":[...],"totalUploaded":1,...}
```

**Test 5: List Files (with file)**
```bash
curl http://localhost:8080/api/files
# Expected: {"files":[{"path":"test-file.txt",...}],"count":1,...}
```

**Test 6: Download the File**
```bash
curl -O http://localhost:8080/api/download?path=test-file.txt
# Expected: File downloaded as test-file.txt
```

**Test 7: Delete the File**
```bash
curl -X DELETE http://localhost:8080/api/delete?path=test-file.txt
# Expected: {"success":true,...}
```

### 4. Load Testing with Apache Bench

```bash
# Install if needed
brew install httpd

# Test 100 requests with 10 concurrent
ab -n 100 -c 10 http://localhost:8080/api/health

# Test file upload (create a 1MB test file)
dd if=/dev/zero of=test-1mb.bin bs=1M count=1

# Benchmark upload
ab -n 10 -c 2 -p test-1mb.bin \
  -T "application/octet-stream" \
  http://localhost:8080/api/upload
```

### 5. UI Testing

1. **Open browser:** `http://localhost:8080`
2. **Check Network Section:**
   - IP address displays correctly
   - Hostname displays correctly
   - Access URL is clickable
   - Copy button works
   - Refresh button updates info
   - Test Connection modal opens

3. **Check Upload Section:**
   - Upload area highlights on drag
   - File selection dialog opens
   - Folder selection dialog opens
   - Progress bar appears during upload
   - Success message shows after upload

4. **Check Files Section:**
   - Files list shows uploaded files
   - Download button works
   - Delete button works
   - File sizes display correctly

### 6. Network Testing (LAN)

On another device on the same Wi-Fi:

```bash
# Get server IP from the UI (e.g., 192.168.1.10)
# Then test from client:

curl http://192.168.1.10:8080/api/health

# Open browser to: http://192.168.1.10:8080
# Perform upload/download/delete tests
```

### 7. Test Connection Feature

In the UI:
1. Click "Test Connection"
2. Enter your IP (shown in Network Configuration)
3. Click "Test"
4. Should show "Connection successful"

### 8. Folder Upload Test

```bash
# Create test directory structure
mkdir -p test-folder/subfolder/nested
echo "File 1" > test-folder/file1.txt
echo "File 2" > test-folder/subfolder/file2.txt
echo "File 3" > test-folder/subfolder/nested/file3.txt

# In UI: Click "Select Folder" and choose test-folder
# Verify all files are uploaded with folder structure
```

### 9. Large File Test

```bash
# Create a 100MB test file
dd if=/dev/zero of=test-large.bin bs=1M count=100

# Upload via curl
curl -X POST http://localhost:8080/api/upload \
  -F "files=@test-large.bin"

# Should complete successfully and show progress
```

### 10. Stress Test

```bash
#!/bin/bash
# Upload 50 files rapidly
for i in {1..50}; do
  echo "Test file $i" > test-$i.txt
  curl -X POST http://localhost:8080/api/upload \
    -F "files=@test-$i.txt" &
done
wait
echo "All uploads completed"

# Check files
curl http://localhost:8080/api/files | jq '.count'
```

---

## 🐛 Debugging

### Enable Debug Logging

Edit `src/main/resources/application.yml`:
```yaml
logging:
  level:
    root: DEBUG
    org.example: DEBUG
```

Rebuild and run:
```bash
mvn clean package -DskipTests
java -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

### Monitor Logs

```bash
# View application logs
tail -f logs/filetransfer.log

# Search for errors
grep ERROR logs/filetransfer.log

# Watch logs in real-time
tail -f logs/filetransfer.log | grep -E "ERROR|WARN"
```

### Check Network Ports

```bash
# Check if port 8080 is listening
lsof -i :8080

# Check all Java processes
jps -l

# Monitor network connections
netstat -an | grep 8080
```

### Verify Uploaded Files

```bash
# List all uploaded files
find uploads -type f

# Check disk usage
du -sh uploads/

# Count files
find uploads -type f | wc -l
```

---

## 📊 Performance Tuning

### JVM Heap Size

```bash
# Allocate 4GB heap
java -Xmx4G -Xms2G -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

### Max File Upload Size

Edit `src/main/resources/application.yml`:
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10GB      # Increase from 5GB
      max-request-size: 10GB
```

### Connection Timeout

```bash
java -jar target/FileTransfer-1.0-SNAPSHOT.jar \
  --server.tomcat.connection-timeout=60000 \
  --server.servlet.session.timeout=30m
```

---

## 🔐 Security Testing

### Path Traversal Attempts

```bash
# Should fail
curl http://localhost:8080/api/download?path=../../etc/passwd

# Should fail
curl -X DELETE http://localhost:8080/api/delete?path=../../../
```

### CORS Testing

```bash
# Test CORS headers
curl -H "Origin: http://other-domain.com" \
  -H "Access-Control-Request-Method: POST" \
  -v http://localhost:8080/api/files
```

### File Permission Testing

```bash
# Make uploads directory read-only
chmod 444 uploads/

# Try to upload (should fail)
curl -X POST http://localhost:8080/api/upload \
  -F "files=@test.txt"

# Restore permissions
chmod 755 uploads/
```

---

## 📈 Monitoring

### System Metrics

```bash
# Monitor CPU and memory
top -p $(pgrep -f FileTransfer)

# Check file descriptors
lsof -p $(pgrep -f FileTransfer) | wc -l
```

### Application Metrics

```bash
# Using watch to monitor
watch -n 1 'curl -s http://localhost:8080/api/files | jq .count'
```

---

## ✅ Final Checklist Before Production

- [ ] All tests pass
- [ ] No compilation warnings
- [ ] No startup errors
- [ ] Health check responds
- [ ] Upload/download works
- [ ] File listing works
- [ ] Delete works
- [ ] Network info displays correctly
- [ ] Works on LAN from another device
- [ ] Firewall rules configured
- [ ] Adequate disk space available
- [ ] Logs directory writable
- [ ] JVM heap size appropriate
- [ ] Max file size configured correctly
- [ ] Service can be started/stopped cleanly

---

## 🚨 Troubleshooting During Testing

### Port Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or use a different port
java -jar target/FileTransfer-1.0-SNAPSHOT.jar --server.port=8081
```

### Out of Disk Space

```bash
# Check available space
df -h

# Clear old uploads
rm -rf uploads/*

# Check log size
du -sh logs/
```

### Memory Issues

```bash
# Monitor memory usage
free -h

# Reduce heap size
java -Xmx1G -Xms512M -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

### Slow Performance

```bash
# Check if CPU is bottleneck
top

# Check if disk I/O is bottleneck
iostat -x 1 5

# Check network bandwidth
iftop
```

---

## 📝 Test Report Template

```
Date: YYYY-MM-DD
Tester: [Name]
Platform: [OS/Java Version]

Test Results:
- [ ] Health Check: PASS/FAIL
- [ ] Network Info: PASS/FAIL
- [ ] File Upload: PASS/FAIL
- [ ] File Download: PASS/FAIL
- [ ] File Delete: PASS/FAIL
- [ ] Folder Upload: PASS/FAIL
- [ ] LAN Access: PASS/FAIL
- [ ] Large File: PASS/FAIL
- [ ] Multiple Files: PASS/FAIL
- [ ] Connection Test: PASS/FAIL

Issues Found:
1. [Issue 1]
2. [Issue 2]

Notes:
[Additional notes]
```

---

For more information, see README.md, QUICKSTART.md, and API.md
