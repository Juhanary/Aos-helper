package com.example.aoshelper.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Faction (esim. Stormcast Eternals, Skaven, Idoneth Deepkin).
 * Vaatimus: 1:N -relaatio Faction -> Unit. Vähintään 5 validoitavaa kenttää.
 */
@Entity
@Table(name = "faction")
@Getter
@Setter
@NoArgsConstructor
public class Faction extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 100)
    @Column(unique = true, nullable = false, length = 100)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GrandAlliance grandAlliance;

    @NotBlank
    @Size(min = 2, max = 200)
    @Column(nullable = false, length = 200)
    private String battleTraitName;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @NotNull
    @PastOrPresent
    @Column(nullable = false)
    private LocalDate releaseDate;

    /** 1:N -relaatio Unit:eihin. */
    @OneToMany(mappedBy = "faction", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Unit> units = new ArrayList<>();

    public Faction(String name, GrandAlliance grandAlliance, String battleTraitName, LocalDate releaseDate) {
        this.name = name;
        this.grandAlliance = grandAlliance;
        this.battleTraitName = battleTraitName;
        this.releaseDate = releaseDate;
    }
}
