package com.amarnath.electrical.service;

import com.amarnath.electrical.model.Project;
import com.amarnath.electrical.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Project> getProjectsByCategory(String category) {
        if (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("ALL")) {
            return getAllProjects();
        }
        return projectRepository.findByCategoryIgnoreCaseOrderByCreatedAtDesc(category);
    }

    @Transactional
    public Project saveProject(Project project) {
        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }
}
