
package com.revive.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;

@Service
public class AiImageValidatorservice {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final long MAX_PIXELS = 25_000_000L;

    public byte[] validateAndRead(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload an image."
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Image size must not exceed 5 MB."
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/png"))) {

            throw new IllegalArgumentException(
                    "Only JPG and PNG images are supported."
            );
        }

        try {
            byte[] imageBytes = file.getBytes();

            try (ImageInputStream input =
                         ImageIO.createImageInputStream(
                                 new ByteArrayInputStream(imageBytes))) {

                if (input == null) {
                    throw new IllegalArgumentException(
                            "Invalid image file."
                    );
                }

                Iterator<ImageReader> readers =
                        ImageIO.getImageReaders(input);

                if (!readers.hasNext()) {
                    throw new IllegalArgumentException(
                            "The uploaded file is not a valid image."
                    );
                }

                ImageReader reader = readers.next();

                try {
                    reader.setInput(input, true, true);

                    String format = reader.getFormatName()
                            .toLowerCase(Locale.ROOT);

                    boolean validJpeg = format.equals("jpeg")
                            && contentType.equalsIgnoreCase("image/jpeg");

                    boolean validPng = format.equals("png")
                            && contentType.equalsIgnoreCase("image/png");

                    if (!validJpeg && !validPng) {
                        throw new IllegalArgumentException(
                                "Image format does not match its content."
                        );
                    }

                    int width = reader.getWidth(0);
                    int height = reader.getHeight(0);

                    if (width <= 0 || height <= 0
                            || (long) width * height > MAX_PIXELS) {
                        throw new IllegalArgumentException(
                                "Image dimensions are too large."
                        );
                    }

                } finally {
                    reader.dispose();
                }
            }

            return imageBytes;

        } catch (IOException ex) {
            throw new IllegalArgumentException(
                    "Unable to read the uploaded image."
            );
        }
    }
}
