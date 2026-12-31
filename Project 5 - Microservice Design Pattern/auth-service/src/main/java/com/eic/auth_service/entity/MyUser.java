package com.eic.auth_service.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * A registered user, stored in the {@code users} table.
 * {@code password} holds the BCrypt hash, never the plain text, and new users get {@link Role#USER} by default.
 */
@Entity
@Table(name = "users")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class MyUser
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(unique = true, nullable = false)
    private String email;
    @ToString.Exclude // keeps the hash out of logs
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;
}
