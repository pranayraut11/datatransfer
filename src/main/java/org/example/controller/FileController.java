package org.example.controller;

import org.example.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FileController {
    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    @GetMapping("/files")
    public ResponseEntity<Map<String, Object>> listFiles() {
        Map<String, Object> response = new HashMap<>();
        List<FileUtil.FileInfo> allFiles = FileUtil.listAllFiles();

        // Separate folders and files at top level
        List<Map<String, Object>> topLevelItems = new ArrayList<>();
        Set<String> topLevelFolders = new HashSet<>();
        Set<String> topLevelFiles = new HashSet<>();

        // First pass: collect all top-level items
        for (FileUtil.FileInfo file : allFiles) {
            String path = file.path;

            if (path.contains("/")) {
                // It's inside a folder - extract top-level folder name
                String folderName = path.split("/")[0];
                topLevelFolders.add(folderName);
            } else {
                // It's a top-level file
                topLevelFiles.add(path);
            }
        }

        // Add all top-level folders
        for (String folderName : topLevelFolders) {
            Map<String, Object> folderInfo = new HashMap<>();
            folderInfo.put("name", folderName);
            folderInfo.put("path", folderName);
            folderInfo.put("isDirectory", true);
            folderInfo.put("type", "folder");

            // Count files in this folder recursively
            int fileCount = (int) allFiles.stream()
                    .filter(f -> f.path.startsWith(folderName + "/"))
                    .count();
            folderInfo.put("fileCount", fileCount);

            topLevelItems.add(folderInfo);
        }

        // Add all top-level files
        for (String fileName : topLevelFiles) {
            FileUtil.FileInfo fileData = allFiles.stream()
                    .filter(f -> f.path.equals(fileName))
                    .findFirst()
                    .orElse(null);

            if (fileData != null) {
                Map<String, Object> fileInfo = new HashMap<>();
                fileInfo.put("name", fileName);
                fileInfo.put("path", fileName);
                fileInfo.put("isDirectory", false);
                fileInfo.put("type", "file");
                fileInfo.put("size", fileData.size);
                fileInfo.put("formattedSize", FileUtil.formatFileSize(fileData.size));

                topLevelItems.add(fileInfo);
            }
        }

        response.put("files", topLevelItems);
        response.put("count", topLevelItems.size());
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/files-in-folder")
    public ResponseEntity<Map<String, Object>> getFilesInFolder(@RequestParam("folderPath") String folderPath) {
        Map<String, Object> response = new HashMap<>();
        List<FileUtil.FileInfo> allFiles = FileUtil.listAllFiles();

        List<Map<String, Object>> folderContents = new ArrayList<>();
        Set<String> processedSubFolders = new HashSet<>();
        Set<String> addedFiles = new HashSet<>();

        for (FileUtil.FileInfo file : allFiles) {
            // Check if file is within this folder
            if (file.path.startsWith(folderPath + "/")) {
                String relativePath = file.path.substring((folderPath + "/").length());

                // Check if it contains a slash (nested item)
                if (relativePath.contains("/")) {
                    // It's a nested folder or file in a nested folder
                    String[] parts = relativePath.split("/", 2); // Split only on first slash
                    String subFolder = parts[0];

                    // Only add each subfolder once
                    if (!processedSubFolders.contains(subFolder)) {
                        processedSubFolders.add(subFolder);

                        Map<String, Object> folderInfo = new HashMap<>();
                        folderInfo.put("name", subFolder);
                        folderInfo.put("path", folderPath + "/" + subFolder);
                        folderInfo.put("isDirectory", true);
                        folderInfo.put("type", "folder");

                        // Count files in this subfolder recursively
                        int fileCount = (int) allFiles.stream()
                                .filter(f -> f.path.startsWith(folderPath + "/" + subFolder + "/"))
                                .count();
                        folderInfo.put("fileCount", fileCount);

                        folderContents.add(folderInfo);
                    }
                } else {
                    // It's a direct file in this folder (not in any subfolder)
                    if (!addedFiles.contains(file.path)) {
                        addedFiles.add(file.path);

                        Map<String, Object> fileInfo = new HashMap<>();
                        fileInfo.put("name", new java.io.File(file.path).getName());
                        fileInfo.put("path", file.path);
                        fileInfo.put("isDirectory", false);
                        fileInfo.put("size", file.size);
                        fileInfo.put("formattedSize", FileUtil.formatFileSize(file.size));
                        fileInfo.put("type", "file");

                        folderContents.add(fileInfo);
                    }
                }
            }
        }

        response.put("files", folderContents);
        response.put("folderPath", folderPath);
        response.put("count", folderContents.size());
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }


    @GetMapping("/download-folder")
    public ResponseEntity<Resource> downloadFolder(@RequestParam("folderPath") String folderPath) {
        try {
            Path folderToZip = FileUtil.getUploadDir().resolve(folderPath);

            // Security check
            Path realPath = folderToZip.toRealPath();
            Path uploadDirPath = FileUtil.getUploadDir().toRealPath();
            if (!realPath.startsWith(uploadDirPath)) {
                logger.warn("Attempted to download folder outside uploads directory: {}", folderPath);
                return ResponseEntity.notFound().build();
            }

            if (!Files.isDirectory(folderToZip)) {
                logger.warn("Path is not a directory: {}", folderPath);
                return ResponseEntity.badRequest().build();
            }

            // Create zip file (without compression)
            Path zipFile = Files.createTempFile("download_", ".zip");
            FileUtil.zipFolder(folderToZip, zipFile);

            Resource resource = new FileSystemResource(zipFile.toFile());
            String zipFileName = new java.io.File(folderPath).getName() + ".zip";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + zipFileName + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/zip")
                    .body(resource);

        } catch (IOException e) {
            logger.error("Error downloading folder: {}", folderPath, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFiles(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "paths", required = false) String[] paths) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> uploadedFiles = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            try {
                if (file.isEmpty()) {
                    errors.add("File " + file.getOriginalFilename() + " is empty");
                    continue;
                }

                String relativePath;
                if (paths != null && i < paths.length && !paths[i].isEmpty()) {
                    relativePath = paths[i];
                } else {
                    relativePath = file.getOriginalFilename();
                }

                if (relativePath == null || relativePath.isEmpty()) {
                    errors.add("File has no name");
                    continue;
                }

                // Create the full path
                Path uploadPath = FileUtil.getUploadDir().resolve(relativePath);
                Path parentDir = uploadPath.getParent();

                // Create parent directories if they don't exist
                if (parentDir != null) {
                    Files.createDirectories(parentDir);
                }

                // Save the file
                file.transferTo(uploadPath);

                Map<String, Object> fileInfo = new HashMap<>();
                fileInfo.put("originalFilename", file.getOriginalFilename());
                fileInfo.put("relativePath", FileUtil.getRelativePath(uploadPath));
                fileInfo.put("size", file.getSize());
                fileInfo.put("formattedSize", FileUtil.formatFileSize(file.getSize()));
                fileInfo.put("status", "success");

                uploadedFiles.add(fileInfo);
                logger.info("File uploaded: {}", relativePath);
            } catch (IOException e) {
                logger.error("Failed to upload file: {}", file.getOriginalFilename(), e);
                errors.add("Failed to upload " + file.getOriginalFilename() + ": " + e.getMessage());
            }
        }

        response.put("uploadedFiles", uploadedFiles);
        response.put("errors", errors);
        response.put("totalUploaded", uploadedFiles.size());
        response.put("timestamp", System.currentTimeMillis());

        if (errors.isEmpty()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(207).body(response);
        }
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam("path") String path) {
        try {
            Path filePath = FileUtil.getUploadDir().resolve(path);
            Path realPath = filePath.toRealPath();
            Path uploadDirPath = FileUtil.getUploadDir().toRealPath();

            if (!realPath.startsWith(uploadDirPath)) {
                logger.warn("Attempted to download file outside uploads directory: {}", path);
                return ResponseEntity.notFound().build();
            }

            if (!Files.exists(filePath)) {
                logger.warn("File not found: {}", path);
                return ResponseEntity.notFound().build();
            }

            if (Files.isDirectory(filePath)) {
                logger.warn("Cannot download directory: {}", path);
                return ResponseEntity.badRequest().build();
            }

            Resource resource = new FileSystemResource(filePath);
            String filename = filePath.getFileName().toString();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/octet-stream")
                    .body(resource);

        } catch (IOException e) {
            logger.error("Error downloading file: {}", path, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deleteFile(@RequestParam("path") String path) {
        Map<String, Object> response = new HashMap<>();

        try {
            Path filePath = FileUtil.getUploadDir().resolve(path);
            Path realPath = filePath.toRealPath();
            Path uploadDirPath = FileUtil.getUploadDir().toRealPath();

            if (!realPath.startsWith(uploadDirPath)) {
                logger.warn("Attempted to delete file outside uploads directory: {}", path);
                response.put("success", false);
                response.put("message", "Invalid file path");
                return ResponseEntity.badRequest().body(response);
            }

            if (FileUtil.deleteFile(path)) {
                response.put("success", true);
                response.put("message", "File deleted successfully");
                response.put("deletedPath", path);
                logger.info("File deleted: {}", path);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to delete file");
                return ResponseEntity.status(500).body(response);
            }
        } catch (IOException e) {
            logger.error("Error deleting file: {}", path, e);
            response.put("success", false);
            response.put("message", "Error deleting file: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
