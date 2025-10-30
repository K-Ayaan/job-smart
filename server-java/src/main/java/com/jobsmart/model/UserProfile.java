package com.jobsmart.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "user_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserProfile {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false, unique = true)
  private Long userId;

  @Column(name = "skills", columnDefinition = "TEXT")
  private String skillsCsv;

  @Column(name = "preferred_location")
  private String preferredLocation;

  @Column(name = "experience_years")
  private Integer experienceYears;
}
