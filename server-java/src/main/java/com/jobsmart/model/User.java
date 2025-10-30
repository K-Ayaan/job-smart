package com.jobsmart.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

// @Entity @Table(name="users")
// @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
// public class User {
//   @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
//   private Long id;

//   @NotBlank
//   @Column(name = "username", unique = true, nullable = false, length = 50)
//   private String username;

//   @Email @NotBlank
//   @Column(name = "email", unique = true, nullable = false, length = 100)
//   private String email;

//   @NotBlank
//   @Column(name = "password", nullable = false, length = 255)
//   private String password;

//   @Enumerated(EnumType.STRING)
//   @Column(name = "role", nullable = false, columnDefinition = "ENUM('USER','ADMIN') default 'USER'")
//   @Enumerated(EnumType.STRING)
//   private Role role = Role.USER;

//   @Column(name = "created_at", insertable = false, updatable = false)
//   private LocalDateTime createdAt;

//   public enum Role { USER, ADMIN }
// }


// @Entity
// @Table(name="users")
// @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
// public class User {
//     @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @NotBlank
//     @Column(name = "username", unique = true, nullable = false, length = 50)
//     private String username;

//     @Email @NotBlank
//     @Column(name = "email", unique = true, nullable = false, length = 100)
//     private String email;

//     @NotBlank
//     @Column(name = "password", nullable = false, length = 255)
//     private String password; // matches the DB column

//     @Enumerated(EnumType.STRING)
//     @Column(name = "role", nullable = false)
//     private Role role = Role.USER;

//     @Column(name = "created_at", insertable = false, updatable = false)
//     private LocalDateTime createdAt;

//     public enum Role { USER, ADMIN }
// }


@Entity
@Table(name="users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    @Email @NotBlank
    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    @NotBlank
    @Column(name = "password", nullable = false, length = 255)
    private String password; // must match builder field in service

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    
    @Builder.Default
    private Role role = Role.USER;


    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum Role { USER, ADMIN }
}
