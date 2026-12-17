package com.revive.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class StorageService {
    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp");
    private final Path root;
    public StorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        try { Files.createDirectories(root); }
        catch (IOException e) { throw new IllegalStateException("Could not initialize upload directory.", e); }
    }
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Please select an image.");
        if (file.getSize() > 5L * 1024 * 1024) throw new IllegalArgumentException("Image must be 5 MB or smaller.");
        if (!ALLOWED.contains(file.getContentType()))
            throw new IllegalArgumentException("Only JPEG, PNG and WebP images are allowed.");
        String ext = switch (file.getContentType()) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> ".webp";
        };
        String filename = UUID.randomUUID() + ext;
        try {
            Path destination = root.resolve(filename).normalize();
            if (!destination.startsWith(root)) throw new IllegalArgumentException("Invalid file path.");
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + filename;
        } catch (IOException e) { throw new IllegalStateException("Image upload failed.", e); }
    }
    public Path getRoot() { return root; }
}
