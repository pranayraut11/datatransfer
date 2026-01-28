# 🎯 Getting Started - Complete Setup Guide

Welcome to the **LAN File Transfer Web Application**! This guide will help you get up and running in minutes.

## ⚡ 1-Minute Quick Start

```bash
# Navigate to project
cd /Users/p.raut/Git/FileTransfer

# Run the application
./run.sh

# Open in browser
# http://localhost:8080
```

That's it! The application is now running.

---

## 📋 Prerequisites

- **Java 21+** - Check with `java -version`
- **Maven 3.6+** (optional) - Check with `mvn -v`
- **Web browser** - Chrome, Firefox, Safari, Edge
- **Same Wi-Fi network** - For LAN access

### Install Java (if needed)

**macOS:**
```bash
# Using Homebrew
brew install java

# Or download from oracle.com
```

**Linux:**
```bash
sudo apt-get install openjdk-21-jdk
```

**Windows:**
Download from: https://www.oracle.com/java/technologies/downloads/

---

## 🚀 Running the Application

### Method 1: Using the Run Script (Easiest)

```bash
cd /Users/p.raut/Git/FileTransfer
./run.sh
```

**Optional: Change port**
```bash
./run.sh 9000
```

### Method 2: Direct JAR Execution

```bash
cd /Users/p.raut/Git/FileTransfer
java -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

### Method 3: Using Maven (Development)

```bash
cd /Users/p.raut/Git/FileTransfer
mvn spring-boot:run
```

---

## 🌐 Access the Application

### On Your Computer
Open your browser and go to:
```
http://localhost:8080
```

### From Another PC on Same Wi-Fi
1. Look at the application - it shows your local IP (e.g., `192.168.1.10`)
2. Open browser on another PC to:
```
http://192.168.1.10:8080
```

---

## 📖 What You'll See

### Network Configuration Section
- **Local IP Address** - Your computer's local IP
- **Hostname** - Your computer's hostname
- **Access URL** - Full URL (click Copy button)
- **Test Connection** - Verify connectivity from other devices

### Upload Files Section
- **Drag & Drop Area** - Drag files directly here
- **Select Files** - Choose multiple files
- **Select Folder** - Upload entire folder with structure
- **Progress Bar** - Watch upload progress per file

### Uploaded Files Section
- **File List** - All your uploaded files
- **Download** - Download any file
- **Delete** - Remove files

---

## 💾 File Storage

All uploaded files are stored in:
```
uploads/
```

**Example structure after uploading:**
```
uploads/
├── document.pdf
├── presentation.pptx
└── MyFolder/
    ├── photo1.jpg
    ├── photo2.jpg
    └── subfolder/
        └── notes.txt
```

---

## 🎯 Common Tasks

### Upload a File
1. Click "Select Files" button
2. Choose a file
3. Wait for upload to complete
4. File appears in the "Uploaded Files" list

### Upload a Folder
1. Click "Select Folder" button
2. Choose a folder
3. All files and subfolders are uploaded
4. Folder structure is preserved

### Download a File
1. Find file in "Uploaded Files" list
2. Click "⬇ Download" button
3. File downloads to your Downloads folder

### Delete a File
1. Find file in "Uploaded Files" list
2. Click "🗑 Delete" button
3. Confirm deletion
4. File is removed from server

### Access from Another Device
1. Note the IP address shown in the app (e.g., `192.168.1.10`)
2. On another device on same Wi-Fi, open browser
3. Go to: `http://192.168.1.10:8080`
4. Upload/download files as normal

### Test Connection
1. Click "Test Connection" button
2. Enter the host IP/hostname
3. Keep port as 8080 (or your custom port)
4. Click "Test"
5. Will show success or failure

---

## 🛑 Stopping the Application

### If Running in Terminal
Press `Ctrl+C` to stop

### If Running in Background
```bash
# Find the process
ps aux | grep FileTransfer

# Kill it
kill <PID>

# Or force kill
pkill -9 java
```

---

## 🔧 Configuration

### Change Port

**Method 1: Command line**
```bash
java -jar target/FileTransfer-1.0-SNAPSHOT.jar --server.port=9000
```

**Method 2: Edit application.yml**
```yaml
server:
  port: 9000
```

Then rebuild and run.

### Change Maximum File Size

Edit `src/main/resources/application.yml`:
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10GB    # Change from 5GB
      max-request-size: 10GB
```

Rebuild:
```bash
mvn clean package -DskipTests
```

---

## 🧪 Quick Test

Verify everything is working:

```bash
# Test 1: Health Check
curl http://localhost:8080/api/health

# Test 2: Get Network Info
curl http://localhost:8080/api/network-info | jq

# Test 3: List Files
curl http://localhost:8080/api/files | jq

# Test 4: Create a test file
echo "Hello" > test.txt

# Test 5: Upload
curl -X POST http://localhost:8080/api/upload \
  -F "files=@test.txt"

# Test 6: List Files Again
curl http://localhost:8080/api/files | jq

# Test 7: Download
curl -O http://localhost:8080/api/download?path=test.txt

# Test 8: Delete
curl -X DELETE http://localhost:8080/api/delete?path=test.txt

# Cleanup
rm -f test.txt
```

---

## 🐛 Troubleshooting

### Problem: "Port 8080 already in use"
**Solution:**
```bash
# Kill the process using the port
lsof -i :8080
kill -9 <PID>

# Or use a different port
./run.sh 8081
```

### Problem: "Cannot connect from another PC"
**Solutions:**
1. **Verify same Wi-Fi** - Both on same network?
2. **Check IP** - Use the IP shown in the app, not 127.0.0.1
3. **Test connection** - Use "Test Connection" button
4. **Check firewall** - Ensure port 8080 is not blocked
5. **Restart router** - Sometimes helps with network issues

### Problem: "Upload fails"
**Solutions:**
1. **Disk space** - Check available disk space: `df -h`
2. **File permissions** - Fix upload folder: `chmod 755 uploads/`
3. **File size** - Ensure file is within limit (5GB default)
4. **Browser** - Try another browser

### Problem: "Slow upload speed"
**Solutions:**
1. **Network** - Check Wi-Fi signal strength
2. **File size** - Large files take time
3. **Other devices** - Stop other downloads
4. **Use wired** - Wired connection is faster

### Problem: "Out of memory"
**Solution:**
```bash
java -Xmx4G -Xms512M -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

---

## 📚 Documentation

- **README.md** - Complete feature list and overview
- **QUICKSTART.md** - Basic setup guide
- **API.md** - REST API reference with examples
- **TESTING.md** - Testing procedures and deployment
- **PROJECT_SUMMARY.md** - Project details

---

## 💡 Tips & Tricks

### Drag & Drop Multiple Files
Just drag multiple files onto the drop zone at once

### Upload Entire Folder
Click "Select Folder" to preserve directory structure

### Copy Access URL
Click the "Copy" button next to the access URL for easy sharing

### Use Connection Test
Verify connectivity before sharing the URL with others

### Monitor Uploads
Watch the progress bar to track upload status

### Batch Operations with curl
```bash
# Upload multiple files
for file in ~/Downloads/*.pdf; do
  curl -X POST http://localhost:8080/api/upload -F "files=@$file"
done
```

---

## 🔒 Security Notes

- **LAN Only** - This app is for trusted local networks
- **No Password** - Not for internet-facing use
- **All Files Accessible** - Anyone with URL can access files
- **No Encryption** - Files transmitted without encryption over LAN

For production/internet use, consider:
- Adding authentication
- Using HTTPS/TLS
- Firewall restrictions
- VPN for remote access

---

## 📊 System Requirements

| Component | Requirement |
|-----------|-------------|
| Java | 21+ |
| Memory | 512MB minimum (1GB recommended) |
| Disk Space | 1GB minimum |
| Network | Same LAN/Wi-Fi |
| Browser | Any modern browser |
| OS | Windows, macOS, Linux |

---

## 🎉 You're All Set!

Your LAN File Transfer application is ready to use. Enjoy fast and simple file sharing on your local network!

### Next Steps:
1. ✅ Run the application
2. ✅ Open `http://localhost:8080`
3. ✅ Upload a test file
4. ✅ Access from another device on Wi-Fi
5. ✅ Share the URL with others

### Need Help?
- Check QUICKSTART.md for quick reference
- See TESTING.md for advanced features
- Read API.md for API details
- Check logs: `logs/filetransfer.log`

---

**Happy Sharing!** 🚀
