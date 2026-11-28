package com.project.minileaf.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.project.minileaf.entity.Resume;
import java.util.List;


public interface ResumeRepository extends JpaRepository<Resume , UUID>{
    
    //query to find the number of resumes for a user
    List<Resume> findByUserId(UUID id);

    //count of resumes for a user id
    long countByUserId(UUID id);

    //for now lets start with mainitaining list of last 5 resume templates
    @Query("""
       SELECT r
       FROM Resume r
       WHERE r.user.id = :userId
       ORDER BY r.createdDate DESC
       """)
List<Resume> findRecentResumesByUser(UUID userId);
}