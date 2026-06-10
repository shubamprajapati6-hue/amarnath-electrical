package com.amarnath.electrical.repository;

import com.amarnath.electrical.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findAllByOrderByCreatedAtDesc();
    List<Project> findByCategoryIgnoreCaseOrderByCreatedAtDesc(String category);
}
