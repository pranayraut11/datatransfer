package org.example.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.zip.CRC32;

public class FileUtil {
    private static final Logger logger = LoggerFactory.getLogger(FileUtil.class);

    /**
     * Get upload directory path
     */
    public static Path getUploadDir() {
        Path uploadDir = Paths.get("uploads").toAbsolutePath();
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            logger.error("Failed to create uploads directory", e);
        }
        return uploadDir;
    }

    /**
     * Get the relative path for a file within the uploads directory
     */
    public static String getRelativePath(Path file) {
        try {
            return getUploadDir().relativize(file).toString();
        } catch (IllegalArgumentException e) {
            logger.error("Failed to compute relative path", e);
            return file.getFileName().toString();
        }
    }

    /**
     * List all files and folders in uploads directory
     */
    public static List<FileInfo> listAllFiles() {
        List<FileInfo> files = new ArrayList<>();
        Path uploadDir = getUploadDir();

        try {
            Files.walk(uploadDir)
                    .filter(path -> !path.equals(uploadDir))
                    .forEach(path -> {
                        try {
                            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                            String relativePath = getRelativePath(path);
                            files.add(new FileInfo(
                                    relativePath,
                                    attrs.isDirectory(),
                                    attrs.size(),
                                    attrs.lastModifiedTime().toMillis()
                            ));
                        } catch (IOException e) {
                            logger.error("Failed to read file attributes", e);
                        }
                    });
        } catch (IOException e) {
            logger.error("Failed to list files", e);
        }

        return files;
    }

    /**
     * Delete a file or directory recursively
     */
    public static boolean deleteFile(String relativePath) {
        try {
            Path file = getUploadDir().resolve(relativePath);

            // Security check: ensure the resolved path is still within uploads directory
            if (!file.toRealPath().startsWith(getUploadDir().toRealPath())) {
                logger.warn("Attempted to delete file outside uploads directory: {}", relativePath);
                return false;
            }

            if (Files.isDirectory(file)) {
                // Delete recursively
                Files.walk(file)
                        .sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                logger.error("Failed to delete file: {}", path, e);
                            }
                        });
            } else {
                Files.delete(file);
            }

            return true;
        } catch (IOException e) {
            logger.error("Failed to delete file: {}", relativePath, e);
            return false;
        }
    }

    /**
     * Get file size in human-readable format
     */
    public static String formatFileSize(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format("%.2f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    /**
     * Zip a folder and all its contents WITHOUT compression (STORE mode)
     * Files are bundled together without being compressed
     */
    public static void zipFolder(Path folderPath, Path zipPath) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            Files.walk(folderPath)
                    .filter(Files::isRegularFile)
                    .forEach(filePath -> {
                        try {
                            String entryName = folderPath.relativize(filePath).toString();
                            // Read file content
                            byte[] fileContent = Files.readAllBytes(filePath);

                            // Create ZipEntry with STORED method (no compression)
                            ZipEntry entry = new ZipEntry(entryName);
                            entry.setMethod(ZipEntry.STORED);
                            entry.setSize(fileContent.length);
                            entry.setCompressedSize(fileContent.length);

                            // Calculate CRC32
                            CRC32 crc = new CRC32();
                            crc.update(fileContent);
                            entry.setCrc(crc.getValue());

                            // Add entry and write file content
                            zos.putNextEntry(entry);
                            zos.write(fileContent);
                            zos.closeEntry();

                            logger.debug("Added to ZIP: {}", entryName);
                        } catch (IOException e) {
                            logger.error("Failed to add file to ZIP: {}", filePath, e);
                        }
                    });
        }
        logger.info("Folder zipped successfully (no compression): {}", zipPath);
    }

    /**
     * File information DTO
     */
    public static class FileInfo {
        public String path;
        public boolean isDirectory;
        public long size;
        public long lastModified;

        public FileInfo(String path, boolean isDirectory, long size, long lastModified) {
            this.path = path;
            this.isDirectory = isDirectory;
            this.size = size;
            this.lastModified = lastModified;
        }

        public String getFormattedSize() {
            return formatFileSize(size);
        }
    }
}
