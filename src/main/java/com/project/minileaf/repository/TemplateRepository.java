package com.project.minileaf.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.minileaf.entity.Template;

public interface TemplateRepository extends JpaRepository<Template , UUID>{
    
    //query to get list of active templates
    List<Template> findByIsActive(boolean isActive);
}
