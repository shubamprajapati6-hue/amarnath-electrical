package com.amarnath.electrical.controller;

import com.amarnath.electrical.model.Testimonial;
import com.amarnath.electrical.service.TestimonialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TestimonialApiController {

    @Autowired
    private TestimonialService testimonialService;

    // Public endpoint to get testimonials list
    @GetMapping("/testimonials")
    public ResponseEntity<List<Testimonial>> getTestimonials() {
        return ResponseEntity.ok(testimonialService.getAllTestimonials());
    }

    // Secured Admin endpoints to manage testimonials
    @PostMapping("/admin/testimonials")
    public ResponseEntity<Testimonial> addTestimonial(
            @RequestParam("clientName") String clientName,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam("content") String content,
            @RequestParam(value = "stars", defaultValue = "5") Integer stars) {
        try {
            Testimonial testimonial = new Testimonial(clientName, role, content, stars);
            Testimonial saved = testimonialService.saveTestimonial(testimonial);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/admin/testimonials/{id}")
    public ResponseEntity<Void> deleteTestimonial(@PathVariable Long id) {
        try {
            testimonialService.deleteTestimonial(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
