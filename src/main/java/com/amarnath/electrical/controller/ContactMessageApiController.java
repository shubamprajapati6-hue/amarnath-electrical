package com.amarnath.electrical.controller;

import com.amarnath.electrical.model.ContactMessage;
import com.amarnath.electrical.service.ContactMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ContactMessageApiController {

    @Autowired
    private ContactMessageService contactMessageService;

    // Public endpoint to retrieve current CSRF token
    @GetMapping("/csrf")
    public ResponseEntity<java.util.Map<String, String>> getCsrfToken(jakarta.servlet.http.HttpServletRequest request) {
        jakarta.servlet.http.HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute("CSRF_TOKEN");
        if (token == null) {
            java.security.SecureRandom secureRandom = new java.security.SecureRandom();
            byte[] tokenBytes = new byte[24];
            secureRandom.nextBytes(tokenBytes);
            token = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
            session.setAttribute("CSRF_TOKEN", token);
        }
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    // Public endpoint to submit contact form message
    @PostMapping("/contact-messages")
    public ResponseEntity<ContactMessage> submitMessage(@RequestBody ContactMessage message) {
        try {
            ContactMessage saved = contactMessageService.saveMessage(message);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Secured Admin endpoints
    @GetMapping("/admin/contact-messages")
    public ResponseEntity<List<ContactMessage>> getMessages() {
        return ResponseEntity.ok(contactMessageService.getAllMessages());
    }

    @PutMapping("/admin/contact-messages/{id}")
    public ResponseEntity<ContactMessage> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            ContactMessage updated = contactMessageService.updateMessageStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/admin/contact-messages/{id}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long id) {
        try {
            contactMessageService.deleteMessage(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
