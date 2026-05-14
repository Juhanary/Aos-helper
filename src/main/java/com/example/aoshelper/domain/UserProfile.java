package com.example.aoshelper.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Käyttäjäprofiili - 1:1 -relaatio käyttäjään (vaatimus: 1:1 -relaatio).
 * Sisältää AoS-pelaajan lisätietoja kuten suosikkifaction.
 * Vähintään 5 validoitavaa kenttää.
 */
@Entity
@Table(name = "user_profile")
@Getter
@Setter
@NoArgsConstructor
public class UserProfile extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 1, max = 100)
    @Column(nullable = false, length = 100)
    private String favoriteFaction;

    @NotNull
    @Min(0)
    @Max(80)
    @Column(nullable = false)
    private Integer experienceYears = 0;

    @Size(max = 500)
    @Column(length = 500)
    private String bio;

    @Pattern(regexp = "^$|^[A-Za-z0-9_.#]{2,40}$",
             message = "Discord-tunnus saa sisältää vain kirjaimia, numeroita, _ . # -merkkejä")
    @Size(max = 40)
    @Column(length = 40)
    private String discordHandle;

    @Size(max = 255)
    @Column(length = 255)
    private String avatarPath;

    /** 1:1 -relaation toinen pää. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;
}
