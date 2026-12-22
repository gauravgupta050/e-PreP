package com.examprep.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 40) private String code;
    @Column(nullable = false, length = 120) private String name;
    @Column(length = 500) private String description;
    @Column(name = "price_paise", nullable = false) private int pricePaise;
    @Column(nullable = false, length = 3) private String currency = "INR";
    @Column(name = "duration_days", nullable = false) private int durationDays = 365;
    @Column(nullable = false) private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getPricePaise() { return pricePaise; }
    public String getCurrency() { return currency; }
    public int getDurationDays() { return durationDays; }
    public boolean isActive() { return active; }
}
