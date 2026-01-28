# 📡 API Reference - LAN File Transfer

Complete REST API documentation for the LAN File Transfer application.

## Base URL
```
http://<your-local-ip>:8080/api
```

Replace `<your-local-ip>` with the IP shown in the application UI (e.g., `192.168.1.10`)

---

## 🏥 Health & Network Endpoints

### 1. Health Check
Check if the service is running.

```
GET /api/health
```

**Response:** `200 OK`
```json
{
  "status": "UP",
  "message": "LAN File Transfer Service is running",
  "timestamp": 1706335485394
}
```

**Example:**
```bash
curl http://192.168.1.10:8080/api/health
```

---

### 2. Get Network Information
Retrieve local IP, hostname, and network interfaces.

```
GET /api/network-info
```

**Response:** `200 OK`
```json
{
  "localIp": "192.168.1.10",
  "hostname": "MyMacbook",
  "port": 8080,
  "accessUrl": "http://192.168.1.10:8080",
  "networkInterfaces": {
    "en0": "192.168.1.10",
    "en1": "192.168.1.11",
    "en2": "192.168.1.12"
  }
}
```

**Fields:**
- `localIp`: Primary local IPv4 address
- `hostname`: Computer hostname
- `port`: Server port
- `accessUrl`: Full access URL
- `networkInterfaces`: All available network interfaces

**Example:**
```bash
curl http://192.168.1.10:8080/api/network-info | jq
```

---

### 3. Test Connection
Test connectivity to a specific host and port.

```
POST /api/test-connection
Content-Type: application/json
```

**Request Body:**
```json
{
  "host": "192.168.1.15",
  "port": 8080
}
```

**Response:** `200 OK`
```json
{
  "connected": true,
  "host": "192.168.1.15",
  "port": 8080
}
```

**Response (Connection Failed):**
```json
{
  "connected": false,
  "host": "192.168.1.15",
  "port": 8080
}
```

**Parameters:**
- `host` (required): IP address or hostname
- `port` (optional): Port number (default: 8080)

**Example:**
```bash
curl -X POST http://192.168.1.10:8080/api/test-connection \
  -H "Content-Type: application/json" \
  -d '{"host": "192.168.1.15", "port": 8080}'
```

---

## 📁 File Management Endpoints

### 4. List All Files
Get a list of all uploaded files and folders.

```
GET /api/files
```

**Response:** `200 OK`
```json
{
  "files": [
    {
      "path": "document.pdf",
      "isDirectory": false,
      "size": 1048576,
      "lastModified": 1706335485394,
      "formattedSize": "1.00 MB"
    },
    {
      "path": "MyFolder",
      "isDirectory": true,
      "size": 0,
      "lastModified": 1706335485394,
      "formattedSize": "0 B"
    },
    {
      "path": "MyFolder/subfolder/image.jpg",
      "isDirectory": false,
      "size": 2097152,
      "lastModified": 1706335485394,
      "formattedSize": "2.00 MB"
    }
  ],
  "count": 3,
  "timestamp": 1706335485394
}
```

**Fields:**
- `path`: Relative path from uploads directory
- `isDirectory`: Whether it's a folder
- `size`: File size in bytes
- `lastModified`: Last modification timestamp (ms since epoch)
- `formattedSize`: Human-readable file size

**Example:**
```bash
curl http://192.168.1.10:8080/api/files

# Pretty print with jq
curl http://192.168.1.10:8080/api/files | jq '.files[] | {path, size, formattedSize}'
```

---

### 5. Upload Files
Upload single or multiple files with optional folder structure.

```
POST /api/upload
Content-Type: multipart/form-data
```

**Request:** Multipart form data
```
files=<binary file 1>
files=<binary file 2>
paths=relative/path/file1.txt
paths=folder/subfolder/file2.pdf
```

**Response:** `200 OK` or `207 Multi-Status`
```json
{
  "uploadedFiles": [
    {
      "originalFilename": "document.pdf",
      "relativePath": "document.pdf",
      "size": 1048576,
      "formattedSize": "1.00 MB",
      "status": "success"
    },
    {
      "originalFilename": "image.jpg",
      "relativePath": "MyFolder/image.jpg",
      "size": 2097152,
      "formattedSize": "2.00 MB",
      "status": "success"
    }
  ],
  "errors": [],
  "totalUploaded": 2,
  "timestamp": 1706335485394
}
```

**Response (Partial Errors):** `207 Multi-Status`
```json
{
  "uploadedFiles": [
    {
      "originalFilename": "file1.txt",
      "relativePath": "file1.txt",
      "size": 1024,
      "formattedSize": "1.00 KB",
      "status": "success"
    }
  ],
  "errors": [
    "File file2.pdf is empty",
    "Failed to upload file3.docx: Permission denied"
  ],
  "totalUploaded": 1,
  "timestamp": 1706335485394
}
```

**Parameters:**
- `files[]`: One or more files (multipart form-data)
- `paths[]`: Optional file paths for folder structure preservation

**Examples:**

Single file upload:
```bash
curl -X POST http://192.168.1.10:8080/api/upload \
  -F "files=@/path/to/document.pdf"
```

Multiple files:
```bash
curl -X POST http://192.168.1.10:8080/api/upload \
  -F "files=@/path/to/file1.txt" \
  -F "files=@/path/to/file2.pdf"
```

With folder structure:
```bash
curl -X POST http://192.168.1.10:8080/api/upload \
  -F "files=@/path/to/image.jpg" \
  -F "paths=MyFolder/image.jpg"
```

Using curl with all files in a directory:
```bash
for file in /path/to/files/*; do
  curl -X POST http://192.168.1.10:8080/api/upload \
    -F "files=@$file"
done
```

---

### 6. Download File
Download a single file from the server.

```
GET /api/download?path=<file-path>
```

**Query Parameters:**
- `path` (required): Relative path of the file to download

**Response:** `200 OK` with file attachment
- Headers:
  - `Content-Disposition: attachment; filename="filename.pdf"`
  - `Content-Type: application/octet-stream`
  - File binary content

**Error Responses:**
- `404 Not Found`: File not found
- `400 Bad Request`: Invalid path (e.g., directory)
- `500 Internal Server Error`: Server error

**Examples:**

Download a single file:
```bash
curl -O http://192.168.1.10:8080/api/download?path=document.pdf
```

Download and save with custom name:
```bash
curl -O -J http://192.168.1.10:8080/api/download?path=document.pdf \
  -o my-custom-name.pdf
```

Download file from subfolder:
```bash
curl -O http://192.168.1.10:8080/api/download?path=MyFolder/image.jpg
```

With URL encoding (for complex paths):
```bash
curl -O http://192.168.1.10:8080/api/download?path=My%20Folder/My%20File.pdf
```

---

### 7. Delete File or Folder
Delete a file or directory (recursively).

```
DELETE /api/delete?path=<file-path>
```

**Query Parameters:**
- `path` (required): Relative path of file/folder to delete

**Response:** `200 OK`
```json
{
  "success": true,
  "message": "File deleted successfully",
  "deletedPath": "document.pdf"
}
```

**Error Response:** `400 Bad Request`
```json
{
  "success": false,
  "message": "Invalid file path"
}
```

**Error Response:** `500 Internal Server Error`
```json
{
  "success": false,
  "message": "Failed to delete file"
}
```

**Examples:**

Delete a single file:
```bash
curl -X DELETE http://192.168.1.10:8080/api/delete?path=document.pdf
```

Delete a folder and its contents:
```bash
curl -X DELETE http://192.168.1.10:8080/api/delete?path=MyFolder
```

Delete file in subfolder:
```bash
curl -X DELETE http://192.168.1.10:8080/api/delete?path=MyFolder/image.jpg
```

---

## 🔒 Security Headers

All API responses include CORS headers for LAN access:
```
Access-Control-Allow-Origin: *
Access-Control-Allow-Methods: GET, POST, DELETE, OPTIONS
Access-Control-Allow-Headers: Content-Type
```

---

## ⚠️ Common Error Codes

| Code | Description |
|------|-------------|
| `200 OK` | Request successful |
| `207 Multi-Status` | Upload with partial errors |
| `400 Bad Request` | Invalid request or path traversal attempt |
| `404 Not Found` | File or endpoint not found |
| `500 Internal Server Error` | Server error (check logs) |

---

## 📝 Request/Response Examples

### Complete Upload Workflow

**1. Check if service is running**
```bash
curl http://192.168.1.10:8080/api/health
# Response: {"status":"UP", ...}
```

**2. Get network info**
```bash
curl http://192.168.1.10:8080/api/network-info
# Response: {"localIp":"192.168.1.10", ...}
```

**3. List existing files**
```bash
curl http://192.168.1.10:8080/api/files
# Response: {"files": [...], "count": 0}
```

**4. Upload files**
```bash
curl -X POST http://192.168.1.10:8080/api/upload \
  -F "files=@document.pdf" \
  -F "files=@image.jpg"
# Response: {"uploadedFiles": [...], "totalUploaded": 2}
```

**5. List files again**
```bash
curl http://192.168.1.10:8080/api/files
# Response: {"files": [...], "count": 2}
```

**6. Download file**
```bash
curl -O http://192.168.1.10:8080/api/download?path=document.pdf
# File: document.pdf downloaded
```

**7. Delete file**
```bash
curl -X DELETE http://192.168.1.10:8080/api/delete?path=document.pdf
# Response: {"success": true, ...}
```

---

## 🛠️ Batch Operations

### Upload All Files from Directory
```bash
#!/bin/bash
for file in /path/to/upload/*; do
  echo "Uploading $(basename $file)..."
  curl -X POST http://192.168.1.10:8080/api/upload \
    -F "files=@$file" \
    --progress-bar
done
```

### Download All Files
```bash
#!/bin/bash
FILES=$(curl -s http://192.168.1.10:8080/api/files | jq -r '.files[].path')
for file in $FILES; do
  echo "Downloading $file..."
  curl -O "http://192.168.1.10:8080/api/download?path=$(echo $file | jq -sRr @uri)"
done
```

### Delete All Files
```bash
curl -X DELETE http://192.168.1.10:8080/api/delete?path=MyFolder
```

---

## 💡 Tips & Tricks

1. **Pretty print JSON**: Use `| jq` (requires jq installation)
2. **Track progress**: Add `--progress-bar` flag to curl
3. **Verbose output**: Use `-v` flag to see headers
4. **Save response**: Use `-o filename.json` to save responses
5. **Batch operations**: Use shell loops for multiple files

---

## 📊 File Size Limits

- **Max file size**: 5GB (configurable in `application.yml`)
- **Max request size**: 5GB (configurable in `application.yml`)
- **No limit on number of files per upload**

---

## 🔄 Response Status Codes

| Code | Condition |
|------|-----------|
| 200 | All operations successful |
| 207 | Upload with partial success/errors |
| 400 | Bad request or security check failed |
| 404 | Resource not found |
| 500 | Server error |

---

For more information, see README.md and QUICKSTART.md
