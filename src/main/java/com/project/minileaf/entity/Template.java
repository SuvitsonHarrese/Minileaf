package com.project.minileaf.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "templates")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Template {
    
    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(length = 150)
    private String description;

    @Column(length = 100)
    private String name;

    private Integer compilationCount;

    @Column(nullable = false)
    private boolean isActive;

}
