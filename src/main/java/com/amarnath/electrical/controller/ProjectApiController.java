package com.amarnath.electrical.controller;

import com.amarnath.electrical.model.Project;
import com.amarnath.electrical.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProjectApiController {

    @Autowired
    private ProjectService projectService;

    // Public endpoint to get projects
    @GetMapping("/projects")
    public ResponseEntity<List<Project>> getProjects(@RequestParam(value = "category", required = false) String category) {
        return ResponseEntity.ok(projectService.getProjectsByCategory(category));
    }

    // Secured Admin endpoints to manage gallery
    @PostMapping("/admin/projects")
    public ResponseEntity<Project> addProject(
            @RequestParam("title") String title,
            @RequestParam("category") String category,
            @RequestParam("imageUrl") String imageUrl,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "completedDate", required = false) String completedDateStr) {
        try {
            LocalDate completedDate = null;
            if (completedDateStr != null && !completedDateStr.trim().isEmpty()) {
                completedDate = LocalDate.parse(completedDateStr);
            }
            Project project = new Project(title, category, imageUrl, description, completedDate);
            Project saved = projectService.saveProject(project);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/admin/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        try {
            projectService.deleteProject(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
