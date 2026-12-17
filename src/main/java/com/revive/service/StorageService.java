
package com.revive.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

@Service
public class StorageService {

    private static final Set<String> ALLOWED =
            Set.of("image/jpeg", "image/png", "image/webp");

    private final Cloudinary cloudinary;

    public StorageService() {
        this.cloudinary = new Cloudinary();
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select an image.");
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("Image must be 5 MB or smaller.");
        }

        if (!ALLOWED.contains(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Only JPEG, PNG and WebP images are allowed."
            );
        }

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "revive",
                            "resource_type", "image"
                    )
            );

            Object secureUrl = result.get("secure_url");

            if (secureUrl == null) {
                throw new IllegalStateException("Cloudinary did not return an image URL.");
            }

            return secureUrl.toString();

        } catch (Exception e) {
            throw new IllegalStateException("Image upload failed.", e);
        }
    }
}
