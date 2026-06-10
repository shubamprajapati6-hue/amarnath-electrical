package com.amarnath.electrical.controller;

import com.amarnath.electrical.model.QuoteRequest;
import com.amarnath.electrical.service.QuoteRequestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuoteRequestApiController {

    private static final Logger logger = LoggerFactory.getLogger(QuoteRequestApiController.class);

    @Autowired
    private QuoteRequestService quoteRequestService;

    // Public endpoint to request a quote (multipart form data)
    @PostMapping(value = "/quote-requests", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> requestQuote(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("mobile") String mobile,
            @RequestParam("serviceType") String serviceType,
            @RequestParam("location") String location,
            @RequestParam("description") String description,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        
        logger.info("Quote request received from: {}, Email: {}", name, email);

        if (file != null && !file.isEmpty()) {
            String originalFilename = file.getOriginalFilename();
            logger.info("Verifying uploaded file: {} (Size: {} bytes)", originalFilename, file.getSize());

            // 1. File size validation
            if (file.getSize() > 10 * 1024 * 1024) { // 10MB
                logger.warn("File upload rejected: Size exceeds 10MB limit. File: {}", originalFilename);
                throw new IllegalArgumentException("File size exceeds 10MB limit.");
            }

            // 2. Extension validation
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            }
            if (!ext.equals(".pdf") && !ext.equals(".png") && !ext.equals(".jpg") && !ext.equals(".jpeg")) {
                logger.warn("File upload rejected: Extension not allowed ({}) for file: {}", ext, originalFilename);
                throw new IllegalArgumentException("Invalid file type. Only PDF, PNG, JPG, and JPEG files are allowed.");
            }

            // 3. MIME type validation
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.equalsIgnoreCase("application/pdf") && 
                                         !contentType.equalsIgnoreCase("image/png") && 
                                         !contentType.equalsIgnoreCase("image/jpeg") &&
                                         !contentType.equalsIgnoreCase("image/jpg"))) {
                logger.warn("File upload rejected: MIME type not allowed ({}) for file: {}", contentType, originalFilename);
                throw new IllegalArgumentException("Invalid file format. Only PDF and images (PNG, JPG) are allowed.");
            }
        }

        try {
            QuoteRequest quoteRequest = new QuoteRequest(name, email, mobile, serviceType, location, description, null);
            QuoteRequest saved = quoteRequestService.saveQuoteRequest(quoteRequest, file);
            logger.info("Quote request successfully saved for client: {}", name);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            logger.error("Failed to process quote request for client: {}", name, e);
            throw new RuntimeException("Failed to save quote request: " + e.getMessage());
        }
    }

    // Secured Admin endpoints
    @GetMapping("/admin/quote-requests")
    public ResponseEntity<List<QuoteRequest>> getQuoteRequests() {
        return ResponseEntity.ok(quoteRequestService.getAllQuoteRequests());
    }

    @PutMapping("/admin/quote-requests/{id}")
    public ResponseEntity<QuoteRequest> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            QuoteRequest updated = quoteRequestService.updateQuoteRequestStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/admin/quote-requests/{id}")
    public ResponseEntity<Void> deleteQuoteRequest(@PathVariable Long id) {
        try {
            quoteRequestService.deleteQuoteRequest(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
