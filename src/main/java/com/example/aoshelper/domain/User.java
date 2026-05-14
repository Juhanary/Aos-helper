package com.example.aoshelper.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Käyttäjäentiteetti.
 * Vaatimus: Spring Security - oma käyttäjäentiteetti, password HASH:na, ei tallenneta selväkielistä salasanaa.
 * Vaatimus: vähintään 5 validoitavaa kenttää (username, passwordHash, email, displayName, role).
 */
@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
public class User extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /** Salasanan hash (BCrypt). Selväkielistä salasanaa ei talleteta. */
    @NotBlank
    @Size(min = 8)
    @Column(nullable = false)
    private String passwordHash;

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String email;

    @NotBlank
    @Size(min = 1, max = 100)
    @Column(nullable = false, length = 100)
    private String displayName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    @Column(nullable = false)
    private boolean enabled = true;

    /** 1:1 -relaatio: Jokaisella käyttäjällä on profiili (vaatimus: 1:1 relaatio). */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private UserProfile profile;

    public User(String username, String passwordHash, String email, String displayName, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
    }
}
