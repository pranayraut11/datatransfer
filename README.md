# 🚀 LAN File Transfer Web Application

A simple, fast, and secure file transfer application for sharing files over your local network (LAN) using Spring Boot and vanilla HTML5 + JavaScript.

## ✨ Features

### Core Functionality
- ✅ **Drag & Drop Upload** - Easily drag files and folders onto the interface
- ✅ **Multi-File Upload** - Upload multiple files simultaneously
- ✅ **Folder Upload** - Upload entire directories with structure preservation
- ✅ **Large File Support** - Handle files up to 5GB with streaming upload
- ✅ **File Management** - View, download, and delete uploaded files
- ✅ **Network Auto-Detection** - Automatically detect and display local IP address
- ✅ **Connection Testing** - Test connectivity to other devices on the network
- ✅ **Simple UI** - No heavy frameworks, pure HTML5 + CSS3 + Vanilla JavaScript
- ✅ **LAN Only** - Designed specifically for local network use
- ✅ **Responsive Design** - Works on desktop and mobile devices

### Technical Features
- Spring Boot 3.2.0
- Java 21
- RESTful API
- Multipart file upload
- File streaming
- CORS enabled for LAN access
- Comprehensive logging
- Folder structure preservation

## 📋 Project Structure

```
FileTransfer/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── Main.java (Spring Boot entry point)
│   │   │   ├── controller/
│   │   │   │   ├── HealthController.java
│   │   │   │   └── FileController.java
│   │   │   └── util/
│   │   │       ├── NetworkUtil.java
│   │   │       └── FileUtil.java
│   │   └── resources/
│   │       ├── static/
│   │       │   └── index.html (Frontend UI)
│   │       └── application.yml (Configuration)
│   └── test/java/
└── uploads/ (Created at runtime)
```

## 🛠️ Installation & Setup

### Prerequisites
- **Java 21+** (Check with `java -version`)
- **Maven 3.6+** (Check with `mvn -v`)
- **Network access** (Same Wi-Fi network as client machines)

### Step 1: Clone or Download the Project

```bash
cd /Users/p.raut/Git/FileTransfer
```

### Step 2: Build the Project

```bash
mvn clean install
```

This will download all dependencies and compile the project.

### Step 3: Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR directly:

```bash
mvn clean package
java -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

### Step 4: Access the Application

The application will start on port 8080 and be accessible at:

- **Local machine**: `http://localhost:8080`
- **From another PC on LAN**: `http://<YOUR_LOCAL_IP>:8080`
  - Replace `<YOUR_LOCAL_IP>` with the IP shown in the UI (e.g., `192.168.1.10`)

The UI will automatically detect and display your local IP address and hostname.

## 🌐 API Endpoints

### Health Check
```bash
GET /api/health

# Response:
{
  "status": "UP",
  "message": "LAN File Transfer Service is running",
  "timestamp": 1234567890
}
```

### Network Information
```bash
GET /api/network-info

# Response:
{
  "localIp": "192.168.1.10",
  "hostname": "MyMacbook",
  "port": 8080,
  "accessUrl": "http://192.168.1.10:8080",
  "networkInterfaces": {
    "en0": "192.168.1.10",
    "en1": "192.168.1.11"
  }
}
```

### List Files
```bash
GET /api/files

# Response:
{
  "files": [
    {
      "path": "document.pdf",
      "isDirectory": false,
      "size": 1024000,
      "lastModified": 1234567890,
      "formattedSize": "1.00 MB"
    },
    {
      "path": "folder/subfolder",
      "isDirectory": true,
      "size": 0,
      "lastModified": 1234567890,
      "formattedSize": "0 B"
    }
  ],
  "count": 2,
  "timestamp": 1234567890
}
```

### Upload Files
```bash
POST /api/upload

# Request (multipart/form-data):
Content-Type: multipart/form-data; boundary=----...
------...
Content-Disposition: form-data; name="files"; filename="document.pdf"

[binary file content]
------...

# Response:
{
  "uploadedFiles": [
    {
      "originalFilename": "document.pdf",
      "relativePath": "document.pdf",
      "size": 1024000,
      "formattedSize": "1.00 MB",
      "status": "success"
    }
  ],
  "errors": [],
  "totalUploaded": 1,
  "timestamp": 1234567890
}
```

### Download File
```bash
GET /api/download?path=document.pdf

# Returns file as attachment with Content-Disposition header
```

### Delete File
```bash
DELETE /api/delete?path=document.pdf

# Response:
{
  "success": true,
  "message": "File deleted successfully",
  "deletedPath": "document.pdf"
}
```

### Test Connection
```bash
POST /api/test-connection

# Request body:
{
  "host": "192.168.1.10",
  "port": 8080
}

# Response:
{
  "connected": true,
  "host": "192.168.1.10",
  "port": 8080
}
```

## 📡 Usage Examples

### Using cURL

#### Check Server Health
```bash
curl http://192.168.1.10:8080/api/health
```

#### Get Network Information
```bash
curl http://192.168.1.10:8080/api/network-info
```

#### Test Connection
```bash
curl -X POST http://192.168.1.10:8080/api/test-connection \
  -H "Content-Type: application/json" \
  -d '{"host": "192.168.1.10", "port": 8080}'
```

#### List Files
```bash
curl http://192.168.1.10:8080/api/files
```

#### Upload Single File
```bash
curl -X POST http://192.168.1.10:8080/api/upload \
  -F "files=@/path/to/file.pdf"
```

#### Upload Multiple Files
```bash
curl -X POST http://192.168.1.10:8080/api/upload \
  -F "files=@/path/to/file1.pdf" \
  -F "files=@/path/to/file2.pdf"
```

#### Download File
```bash
curl -O http://192.168.1.10:8080/api/download?path=document.pdf
```

#### Delete File
```bash
curl -X DELETE http://192.168.1.10:8080/api/delete?path=document.pdf
```

## ⚙️ Configuration

Edit `src/main/resources/application.yml` to customize:

```yaml
server:
  port: 8080              # Change port if needed
  address: 0.0.0.0        # Bind to all interfaces for LAN access

spring:
  servlet:
    multipart:
      max-file-size: 5GB  # Increase/decrease max file size
      max-request-size: 5GB  # Increase/decrease max request size
```

## 🔒 Security Considerations

This application is designed for **LAN use only** with the following security features:

1. **LAN-Only Access** - Bind to `0.0.0.0` for LAN accessibility
2. **Path Traversal Protection** - All file operations verify paths stay within `uploads/` directory
3. **CORS Enabled** - Allow access from all devices on the network
4. **No Authentication Required** - Assumes trusted LAN environment
5. **File Size Limits** - Configurable max file size (default 5GB)

### For Production Use (if needed):
- Add Spring Security with token-based authentication
- Implement HTTPS/TLS encryption
- Add access control lists (ACL)
- Rate limiting and throttling
- Input validation and sanitization

## 📂 File Storage

- All uploaded files are stored in the `uploads/` directory (created at runtime)
- Folder structure is preserved: `uploads/folder/subfolder/file.txt`
- Files can be manually deleted from the `uploads/` directory or via the UI

## 🔧 Troubleshooting

### Cannot Connect from Another PC

1. **Check firewall**: Ensure port 8080 is not blocked
   ```bash
   # macOS: Check if port is listening
   lsof -i :8080
   ```

2. **Verify IP address**: Use the IP displayed in the UI, not `127.0.0.1` or `localhost`

3. **Same Wi-Fi**: Ensure both devices are on the same network

4. **Test connectivity**: Use the "Test Connection" button in the UI

### File Upload Fails

1. **Disk space**: Ensure sufficient disk space in `uploads/` directory
2. **Permissions**: Verify write permissions to `uploads/` directory
   ```bash
   chmod 755 uploads/
   ```

3. **File size**: Check if file exceeds the configured max size

### Port Already in Use

Change the port in `application.yml`:
```yaml
server:
  port: 8081  # Change to 8081 or any available port
```

## 📊 Performance Tips

1. **Large Files**: Use chunked upload (automatically handled by browser)
2. **Multiple Files**: Upload files in batches for better performance
3. **Network Speed**: Performance depends on your LAN speed
4. **Disk I/O**: SSD recommended for faster file operations

## 🚀 Advanced Features (Optional Enhancements)

### Could Add:
- QR code generation for quick URL sharing
- Automatic file deletion after transfer
- Pause/resume upload functionality
- Zip folder before download
- Session-based access control
- Upload speed throttling
- File encryption
- Bandwidth monitoring

## 📝 Logs

Application logs are written to:
- **Console**: Real-time output during development
- **File**: `logs/filetransfer.log` (rotating, max 10MB)

Adjust logging level in `application.yml`:
```yaml
logging:
  level:
    root: INFO
    org.example: DEBUG
```

## 🐛 Debugging

Enable debug mode for detailed logs:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"
```

Or modify `application.yml`:
```yaml
logging:
  level:
    root: DEBUG
    org.example: DEBUG
```

## 📦 Dependencies

- **Spring Boot 3.2.0** - Web framework
- **Spring Web** - REST API support
- **Jackson** - JSON processing
- **SLF4J + Logback** - Logging

## 🤝 Contributing

To add features:
1. Create a new branch
2. Make changes
3. Test thoroughly
4. Submit pull request

## 📄 License

MIT License - Free to use and modify

## 💡 Support

For issues or questions:
1. Check the troubleshooting section
2. Review logs in `logs/filetransfer.log`
3. Verify network configuration
4. Test with cURL commands to isolate issues

## 🎯 Roadmap

- [ ] Add authentication (optional)
- [ ] Support for WebSockets for real-time updates
- [ ] File compression on download
- [ ] Download multiple files as ZIP
- [ ] Resume interrupted uploads
- [ ] Bandwidth monitoring
- [ ] Progressive Web App (PWA) support

---

**Happy File Transferring!** 🎉
