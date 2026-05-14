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
 * Avainsana (esim. INFANTRY, HERO, WIZARD).
 * Vaatimus: M:N -relaatio Unit:eihin. Vähintään 5 validoitavaa kenttää.
 */
@Entity
@Table(name = "keyword")
@Getter
@Setter
@NoArgsConstructor
public class Keyword extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 50)
    @Column(unique = true, nullable = false, length = 50)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KeywordCategory category;

    @Size(max = 500)
    @Column(length = 500)
    private String description;

    @NotNull
    @PastOrPresent
    @Column(nullable = false)
    private LocalDate introducedDate;

    @NotNull
    @Column(nullable = false)
    private Boolean isCore = Boolean.FALSE;

    /** M:N -relaation toinen puoli. */
    @ManyToMany(mappedBy = "keywords", fetch = FetchType.LAZY)
    private Set<Unit> units = new HashSet<>();

    public Keyword(String name, KeywordCategory category, LocalDate introducedDate, Boolean isCore) {
        this.name = name;
        this.category = category;
        this.introducedDate = introducedDate;
        this.isCore = isCore;
    }
}
