
package com.revive.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.net.URI;

import java.util.Map;
import java.util.Set;

@Service
public class StorageService {

    private static final Set<String> ALLOWED =
            Set.of("image/jpeg", "image/png", "image/webp");

    private final Cloudinary cloudinary;

    public StorageService(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret
    ) {

        // Safe diagnostics: never print actual credentials
        System.out.println("========== CLOUDINARY DIAGNOSTICS ==========");
        System.out.println("Cloud Name present: " + !cloudName.isBlank());
        System.out.println("API Key present: " + !apiKey.isBlank());
        System.out.println("API Secret present: " + !apiSecret.isBlank());
        System.out.println("============================================");

        if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
            throw new IllegalStateException(
                    "Cloudinary configuration is missing."
            );
        }

        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select an image.");
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Image must be 5 MB or smaller."
            );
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
                throw new IllegalStateException(
                        "Cloudinary did not return an image URL."
                );
            }

            return secureUrl.toString();

        } catch (Exception e) {
            throw new IllegalStateException("Image upload failed.", e);
        }
    }


public void delete(String imageUrl) {

    if (imageUrl == null || imageUrl.isBlank()) {
        return;
    }

    try {
        URI uri = URI.create(imageUrl);

       if (!"https".equalsIgnoreCase(uri.getScheme()) ||
    !"res.cloudinary.com".equalsIgnoreCase(uri.getHost())) {
    throw new IllegalArgumentException("Invalid Cloudinary image URL.");
}
        String path = uri.getPath();
        int uploadIndex = path.indexOf("/upload/");

        if (uploadIndex < 0) {
            throw new IllegalArgumentException("Invalid Cloudinary image path.");
        }

        String publicId = path.substring(uploadIndex + 8);

        publicId = publicId.replaceFirst("^v\\d+/", "");
        publicId = publicId.replaceFirst("\\.[^./]+$", "");

        if (publicId.isBlank()) {
            throw new IllegalArgumentException("Invalid image public ID.");
        }

        Map<?, ?> result = cloudinary.uploader().destroy(
            publicId,
            ObjectUtils.asMap("resource_type", "image")
        );

        if (!"ok".equals(result.get("result")) &&
            !"not found".equals(result.get("result"))) {
            throw new IllegalStateException("Cloudinary image deletion failed.");
        }

    } catch (Exception e) {
        throw new IllegalStateException("Image deletion failed.", e);
    }
}


}
