# 🚀 Quick Start Guide - LAN File Transfer

## 1️⃣ Prerequisites
- **Java 21+** installed
- **Maven 3.6+** installed
- Both on the same Wi-Fi network

## 2️⃣ Start the Server

### Option A: Using Maven (Development)
```bash
cd /Users/p.raut/Git/FileTransfer
mvn spring-boot:run
```

### Option B: Using the JAR (Production)
```bash
cd /Users/p.raut/Git/FileTransfer
java -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

### Option C: Build and Run
```bash
cd /Users/p.raut/Git/FileTransfer
mvn clean package
java -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

## 3️⃣ Access the Application

Once the server starts, you'll see output like:
```
Started Main in X.XXX seconds (JVM running for X.XXX)
```

**From this computer:**
- Open browser to: `http://localhost:8080`

**From another PC on the same Wi-Fi:**
1. Look at the UI on the server machine - it will show the local IP (e.g., `192.168.1.10`)
2. Open browser on client PC to: `http://192.168.1.10:8080`
3. Or use the "Test Connection" feature to verify connectivity

## 4️⃣ Using the Application

### Upload Files
- **Drag & Drop**: Drag files/folders directly onto the interface
- **Select Files**: Click "Select Files" button for individual files
- **Select Folder**: Click "Select Folder" to upload entire directories

### Download Files
- Click the **⬇ Download** button next to any file

### Delete Files
- Click the **🗑 Delete** button next to any file

### Test Network Connection
- Use "Test Connection" button to verify connectivity from client devices

## 5️⃣ Common Commands

### Check if Server is Running
```bash
curl http://localhost:8080/api/health
```

### Get Network Information
```bash
curl http://localhost:8080/api/network-info
```

### Upload a File via CLI
```bash
curl -X POST http://192.168.1.10:8080/api/upload \
  -F "files=@/path/to/file.txt"
```

### List All Files
```bash
curl http://192.168.1.10:8080/api/files | jq
```

### Download a File
```bash
curl -O http://192.168.1.10:8080/api/download?path=filename.txt
```

## 6️⃣ Troubleshooting

### Can't Find Your IP Address?
Look at the Network Configuration section in the UI - it shows:
- Local IP Address
- Hostname
- Access URL (click Copy button)

### Connection Refused from Another PC?
1. Verify both devices are on same Wi-Fi
2. Check if firewall is blocking port 8080
3. Use "Test Connection" button with the displayed IP
4. Try using hostname instead of IP (if supported)

### Files Not Uploading?
1. Check disk space in `uploads/` directory
2. Verify folder permissions: `chmod 755 uploads/`
3. Check browser console for error messages
4. Try uploading a small test file first

### Want to Change Port?
Edit `src/main/resources/application.yml`:
```yaml
server:
  port: 8081  # Change from 8080 to your desired port
```

## 7️⃣ Features Overview

✅ **Drag & Drop** - Intuitive file upload
✅ **Folder Structure** - Preserve directory hierarchy
✅ **Large Files** - Support for files up to 5GB
✅ **Network Auto-Detection** - Automatic IP discovery
✅ **No Authentication** - Great for LAN (trusted networks)
✅ **Responsive Design** - Works on mobile and desktop
✅ **Real-time Progress** - See upload progress per file

## 8️⃣ File Storage Location

All uploaded files are stored in:
```
uploads/
├── file1.txt
├── file2.pdf
└── MyFolder/
    ├── document.docx
    └── subfolder/
        └── image.jpg
```

**Clear all files:**
```bash
rm -rf uploads/*
```

## 9️⃣ Performance Tips

- **Large Files**: Files upload faster on wired connections
- **Multiple Files**: Upload 10-20 files at once for best performance
- **WiFi**: Use 5GHz band for better speed if available
- **Network**: Ensure no heavy background downloads

## 🔟 Stopping the Server

Press `Ctrl+C` in the terminal where the server is running.

---

## 📊 Project Structure

```
FileTransfer/
├── src/main/
│   ├── java/org/example/
│   │   ├── Main.java              # Spring Boot entry point
│   │   ├── controller/
│   │   │   ├── HealthController   # Health check APIs
│   │   │   └── FileController     # File management APIs
│   │   └── util/
│   │       ├── NetworkUtil        # Network detection
│   │       └── FileUtil           # File operations
│   └── resources/
│       ├── static/index.html      # Web UI
│       └── application.yml        # Configuration
└── uploads/                        # File storage (created at runtime)
```

---

## 🎯 Next Steps

1. ✅ Run the application
2. ✅ Open `http://localhost:8080` in browser
3. ✅ Test with another PC on same Wi-Fi
4. ✅ Upload and download files
5. ✅ Check the full README.md for advanced features

---

**Happy transferring!** 🎉
