package com.example.aoshelper.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "battle_tactic",
       uniqueConstraints = @UniqueConstraint(columnNames = {"card_number", "tier"}))
@Getter
@Setter
@NoArgsConstructor
public class BattleTactic extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 80)
    @Column(nullable = false, length = 80)
    private String cardName;

    @NotNull
    @Min(1) @Max(6)
    @Column(name = "card_number", nullable = false)
    private Integer cardNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BattleTacticTier tier;

    @NotBlank
    @Size(min = 5, max = 600)
    @Column(nullable = false, length = 600)
    private String description;

    @Column(nullable = false)
    private Integer victoryPoints = 5;

    @Size(max = 8)
    @Column(length = 8)
    private String iconEmoji;

    public BattleTactic(String cardName, int cardNumber, BattleTacticTier tier,
                        String description, String iconEmoji) {
        this.cardName = cardName;
        this.cardNumber = cardNumber;
        this.tier = tier;
        this.description = description;
        this.victoryPoints = 5;
        this.iconEmoji = iconEmoji;
    }

    /** Käyttöliittymässä näytettävä nimi: "Kortin nimi – Tier" */
    public String getDisplayName() {
        return cardName + " – " + tier.getDisplayName();
    }
}
