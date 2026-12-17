
package com.revive.controller;

import com.revive.dto.AiReuseRequest;
import com.revive.dto.AiReuseResponse;
import com.revive.exception.AiInvalidRequestException;
import com.revive.service.AiImageValidatorservice;
import com.revive.service.AiRateLimitService;
import com.revive.service.GeminiService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final GeminiService geminiService;
    private final AiRateLimitService rateLimitService;
    private final AiImageValidatorservice imageValidatorservice;

    public AiController(
            GeminiService geminiService,
            AiRateLimitService rateLimitService,
            AiImageValidatorservice imageValidatorservice) {

        this.geminiService = geminiService;
        this.rateLimitService = rateLimitService;
        this.imageValidatorservice = imageValidatorservice;
    }

    // Text-only analysis
    @PostMapping(
            value = "/reuse-assistant",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<AiReuseResponse> analyzeText(
            @Valid @RequestBody AiReuseRequest request,
            Authentication authentication) {

        String suggestion = geminiService.getReuseSuggestion(
                request.description()
        );

        rateLimitService.checkLimit(authentication);

        return ResponseEntity.ok(
                new AiReuseResponse(suggestion)
        );
    }

    // Image-only or image + description analysis
    @PostMapping(
            value = "/reuse-assistant",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<AiReuseResponse> analyzeImage(
            @RequestParam(required = false) String description,
            @RequestPart(required = false) MultipartFile image,
            Authentication authentication) {

        if ((description == null || description.isBlank())
                && (image == null || image.isEmpty())) {

            throw new AiInvalidRequestException(
                    "Provide an item description or an image."
            );
        }

        if (description != null && description.length() > 1000) {
            throw new AiInvalidRequestException(
                    "Description cannot exceed 1000 characters."
            );
        }

        byte[] imageBytes = null;
        String mimeType = null;

        if (image != null && !image.isEmpty()) {
            imageBytes = imageValidatorservice.validateAndRead(image);
            mimeType = image.getContentType();
        }

        String suggestion;

        if (imageBytes != null) {
            suggestion = geminiService.getReuseSuggestion(
                    description,
                    imageBytes,
                    mimeType
            );
        } else {
            suggestion = geminiService.getReuseSuggestion(description);
        }

        rateLimitService.checkLimit(authentication);

        return ResponseEntity.ok(
                new AiReuseResponse(suggestion)
        );
    }
}
