package com.jobsmart.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="jobs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Job {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(length = 200)
  private String title;

  @NotBlank
  @Column(length = 100)
  private String company;

  @NotBlank
  @Column(length = 100)
  private String location;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(name = "skills_csv", columnDefinition = "TEXT")
  private String skillsCsv;


  @Min(0)
  @Column(name = "experience_required")
  private Integer experienceRequired;

  @Column(name = "salary_range", length = 50)
  private String salaryRange;

  @Column(name = "posted_by")
  private Long postedBy;

  @Column(name = "posted_at", insertable = false, updatable = false)
  private LocalDateTime postedAt;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", columnDefinition = "ENUM('ACTIVE','CLOSED') default 'ACTIVE'")
  @Builder.Default
  private Status status = Status.ACTIVE;

  public enum Status { ACTIVE, CLOSED }
}
