package com.example.aoshelper.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Historiatieto Unit-entiteetin muutoksista.
 * Vaatimus: jokaisesta entiteetin muutoksesta jää historiatieto.
 * Tallennetaan tila lisäys/muokkaus/poisto -hetkellä Unit-entityListenerin kautta.
 */
@Entity
@Table(name = "unit_history")
@Getter
@Setter
@NoArgsConstructor
public class UnitHistory {

    public enum ChangeType { CREATE, UPDATE, DELETE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long unitId;

    @Column(nullable = false, length = 100)
    private String unitName;

    @Column(nullable = false, length = 100)
    private String factionName;

    private Integer pointsCost;
    private Integer wounds;
    private Integer move;
    private Integer save;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ChangeType changeType;

    @Column(length = 100)
    private String changedBy;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    @Column(length = 500)
    private String summary;
}
