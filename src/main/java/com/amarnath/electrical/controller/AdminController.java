package com.amarnath.electrical.controller;

import com.amarnath.electrical.model.AdminUser;
import com.amarnath.electrical.repository.AdminUserRepository;
import com.amarnath.electrical.repository.CustomerRepository;
import com.amarnath.electrical.repository.ContactMessageRepository;
import com.amarnath.electrical.repository.ProjectRepository;
import com.amarnath.electrical.repository.QuoteRequestRepository;
import com.amarnath.electrical.repository.TestimonialRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @Autowired
    private QuoteRequestRepository quoteRequestRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TestimonialRepository testimonialRepository;

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam("username") String username,
                                   @RequestParam("password") String password,
                                   HttpServletRequest request) {
        logger.info("Attempting login for username: {}", username);
        Optional<AdminUser> adminOpt = adminUserRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            AdminUser admin = adminOpt.get();
            String hashedInput = hashPassword(password);
            
            if (admin.getPasswordHash().equals(hashedInput)) {
                HttpSession session = request.getSession(true);
                session.setAttribute("adminUser", admin);
                
                logger.info("Successful login for username: {}", username);
                Map<String, String> response = new HashMap<>();
                response.put("name", admin.getName());
                response.put("username", admin.getUsername());
                response.put("status", "SUCCESS");
                return ResponseEntity.ok(response);
            }
        }
        
        logger.warn("Failed login attempt for username: {}", username);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password.");
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            AdminUser admin = (AdminUser) session.getAttribute("adminUser");
            if (admin != null) {
                logger.info("Admin logout successful for username: {}", admin.getUsername());
            }
            session.invalidate();
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestParam("oldPassword") String oldPassword,
                                            @RequestParam("newPassword") String newPassword,
                                            HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminUser") == null) {
            logger.warn("Unauthorized attempt to change password (no active session).");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired or unauthorized.");
        }

        AdminUser sessionAdmin = (AdminUser) session.getAttribute("adminUser");
        logger.info("Password change requested for user: {}", sessionAdmin.getUsername());

        // Validate password strength: min 8 characters, at least 1 uppercase, 1 lowercase, 1 number, 1 special character
        String passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_\\-*?()~])(?=\\S+$).{8,}$";
        if (newPassword == null || !newPassword.matches(passwordPattern)) {
            logger.warn("Password change failed: new password does not meet complexity requirements for user: {}", sessionAdmin.getUsername());
            return ResponseEntity.badRequest().body("Password does not meet complexity requirements (minimum 8 characters, at least one uppercase letter, one lowercase letter, one number, and one special character).");
        }

        Optional<AdminUser> adminOpt = adminUserRepository.findById(sessionAdmin.getId());
        if (adminOpt.isPresent()) {
            AdminUser admin = adminOpt.get();
            String hashedOld = hashPassword(oldPassword);
            if (!admin.getPasswordHash().equals(hashedOld)) {
                logger.warn("Password change failed: current password verification failed for user: {}", sessionAdmin.getUsername());
                return ResponseEntity.badRequest().body("Current password verification failed.");
            }

            admin.setPasswordHash(hashPassword(newPassword));
            adminUserRepository.save(admin);
            session.setAttribute("adminUser", admin);

            logger.info("Password successfully updated for user: {}", sessionAdmin.getUsername());
            return ResponseEntity.ok("Password changed successfully.");
        }

        logger.error("Password change failed: admin user not found in repository.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin user not found.");
    }

    @GetMapping("/check")
    public ResponseEntity<?> checkSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("adminUser") != null) {
            AdminUser admin = (AdminUser) session.getAttribute("adminUser");
            Map<String, String> response = new HashMap<>();
            response.put("name", admin.getName());
            response.put("username", admin.getUsername());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalInquiries", contactMessageRepository.count());
        stats.put("totalQuotations", quoteRequestRepository.count());
        stats.put("totalProjects", projectRepository.count());
        stats.put("totalCustomers", customerRepository.count());
        stats.put("totalTestimonials", testimonialRepository.count());
        
        long pendingInquiries = contactMessageRepository.findAll().stream()
                .filter(i -> i.getStatus().equalsIgnoreCase("PENDING")).count();
        long pendingQuotes = quoteRequestRepository.findAll().stream()
                .filter(q -> q.getStatus().equalsIgnoreCase("PENDING")).count();
        
        stats.put("pendingInquiries", pendingInquiries);
        stats.put("pendingQuotations", pendingQuotes);
        
        return ResponseEntity.ok(stats);
    }
}
