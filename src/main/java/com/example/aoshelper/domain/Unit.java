package com.example.aoshelper.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Yksittäinen yksikkö (esim. Liberators, Stormvermin).
 * Vaatimus: 1:N relaatio Faction:iin (omistettu pää) ja M:N relaatio Keyword:eihin.
 * Vähintään 5 validoitavaa kenttää.
 */
@Entity
@Table(name = "unit")
@Getter
@Setter
@NoArgsConstructor
public class Unit extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull
    @Min(0)
    @Max(2000)
    @Column(nullable = false)
    private Integer pointsCost;

    @NotNull
    @Min(0)
    @Max(20)
    @Column(nullable = false)
    private Integer move;

    @NotNull
    @Min(1)
    @Max(50)
    @Column(nullable = false)
    private Integer wounds;

    @NotNull
    @Min(1)
    @Max(7)
    @Column(name = "save_value", nullable = false)
    private Integer save;

    @NotNull
    @PastOrPresent
    @Column(nullable = false)
    private LocalDate releaseDate;

    /** N:1 -puoli 1:N relaatiosta Faction:iin. */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "faction_id", nullable = false)
    private Faction faction;

    /** M:N -relaatio Keyword:eihin. Liitostauluna unit_keyword.
     *  Ei cascadea: keyword-entiteetit hallitaan itsenäisesti omilla
     *  KeywordRepository-kutsuilla. Hibernate hoitaa join-taulun rivit silti automaattisesti. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "unit_keyword",
            joinColumns = @JoinColumn(name = "unit_id"),
            inverseJoinColumns = @JoinColumn(name = "keyword_id")
    )
    private Set<Keyword> keywords = new HashSet<>();

    public Unit(String name, Integer pointsCost, Integer move, Integer wounds, Integer save,
                LocalDate releaseDate, Faction faction) {
        this.name = name;
        this.pointsCost = pointsCost;
        this.move = move;
        this.wounds = wounds;
        this.save = save;
        this.releaseDate = releaseDate;
        this.faction = faction;
    }
}
