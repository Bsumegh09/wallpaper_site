package com.demopostgre.demo.model;



import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Wallpaper {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(length=500)
    private String title;
    private String tags;
    @Column(length=500)
    private String category;
    private String description;
    private String imgfile; // URL to the image file
    private String resolution; // e.g., "1920x1080" for laptops, "1080x1920" for phones
    private Boolean isActive;
    private LocalDateTime createdAt;
}
