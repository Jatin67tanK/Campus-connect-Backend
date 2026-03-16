package com.capus.edu.Controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class FileUploadController {

    // ── Configure upload directory in application.properties:
    // file.upload-dir=uploads
    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    // ── Configure base URL in application.properties:
    // file.base-url=http://localhost:8080/files
    @Value("${file.base-url:http://localhost:8080/files}")
    private String baseUrl;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {

        // ── 1. VALIDATE ────────────────────────────────────────────────────
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "ERROR", "message", "File is empty"));
        }

        // Only allow PDF and images
        String contentType = file.getContentType();
        if (contentType == null ||
                (!contentType.startsWith("image/") && !contentType.equals("application/pdf"))) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "ERROR",
                            "message", "Only PDF and image files are allowed"));
        }

        // Max 10MB
        if (file.getSize() > 10 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "ERROR",
                            "message", "File size must be less than 10MB"));
        }

        try {
            // ── 2. CREATE UPLOAD DIRECTORY ─────────────────────────────────
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // ── 3. GENERATE UNIQUE FILENAME ────────────────────────────────
            String originalName = file.getOriginalFilename();
            String extension    = "";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }
            String uniqueName = UUID.randomUUID().toString() + extension;

            // ── 4. SAVE FILE ───────────────────────────────────────────────
            Path filePath = uploadPath.resolve(uniqueName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // ── 5. DETERMINE TYPE ──────────────────────────────────────────
            String attachmentType;
            if (contentType.equals("application/pdf")) {
                attachmentType = "PDF";
            } else {
                attachmentType = "IMAGE";
            }

            // ── 6. RETURN RESULT ───────────────────────────────────────────
            String fileUrl = baseUrl + "/" + uniqueName;
            return ResponseEntity.ok(Map.of(
                    "status",         "SUCCESS",
                    "message",        "File uploaded successfully",
                    "url",            fileUrl,
                    "originalName",   originalName != null ? originalName : uniqueName,
                    "attachmentType", attachmentType
            ));

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "ERROR",
                            "message", "Failed to upload file: " + e.getMessage()));
        }
    }
}