package com.example.aoshelper.domain;

import java.util.List;

/**
 * Static data for the 12 GHB 2025-26 battleplans.
 * Source: Wahapedia – wahapedia.ru/aos4/the-rules/general-s-handbook-2025-26/
 */
public record Battleplan(
        String name,
        String table,
        String setup,
        List<String> scoringRules,
        String specialRule
) {
    public static final List<Battleplan> GHB_2025_26 = List.of(

        // ── Table 1 ────────────────────────────────────────────────────────

        new Battleplan("Passing Seasons", "Table 1",
            "6 objectives: 2 Oakenbrow, 2 Gnarlroot, 1 Winterleaf, 1 Heartwood.",
            List.of(
                "Rounds 1, 3, 5: 5 VP per Gnarlroot objective you control.",
                "Rounds 2, 4: 5 VP per Oakenbrow objective you control."
            ),
            "Underdog heals/wards (Rounds 2–4) or gains wound bonus (Rounds 3–5)."),

        new Battleplan("Paths of the Fey", "Table 1",
            "Standard objectives placement.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control 2 or more objectives.",
                "+2 VP if you control more objectives than your opponent."
            ),
            "Underdog may teleport units near objectives; both players may redeploy units lost to combat."),

        new Battleplan("Roiling Roots", "Table 1",
            "Objectives placed in pairs; pairs scored together.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control one complete objective pair.",
                "+2 VP if you control more objectives than your opponent (numerical advantage)."
            ),
            "Underdog grants strike-last to all units at paired objectives."),

        new Battleplan("Cyclic Shifts", "Table 1",
            "Standard objectives; objectives may shift position each round.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control 2 or more objectives.",
                "+2 VP if you control more objectives than your opponent."
            ),
            "Underdog may prevent objective control for one round via Unpredictable Evolution."),

        new Battleplan("Surge of Slaughter", "Table 1",
            "Standard objectives with emphasis on paired central markers.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control both paired central objectives.",
                "+2 VP if you control more objectives than your opponent."
            ),
            "Underdog gains +1 Rend at paired objectives via Defence of the Realm."),

        new Battleplan("Linked Ley Lines", "Table 1",
            "Objectives placed in a line formation across the battlefield.",
            List.of(
                "3 VP if you control 1 or more objectives.",
                "+3 VP if you control 2 or more objectives.",
                "+2 VP per complete paired ley line you control.",
                "+2 VP if you control the central ley line objective."
            ),
            "Underdog gains anti-manifestation Rend and strike-first for manifestations."),

        // ── Table 2 ────────────────────────────────────────────────────────

        new Battleplan("Noxious Nexus", "Table 2",
            "Standard objectives; no objectives can be controlled in Round 1.",
            List.of(
                "5 VP per Oakenbrow objective you control.",
                "+3 VP per Gnarlroot objective you control.",
                "+2 VP per Heartwood objective you control.",
                "+10 VP if you control the Heartwood objective at battle end."
            ),
            "Underdog inflicts mortal damage to enemy units contesting objectives."),

        new Battleplan("The Liferoots", "Table 2",
            "Objectives placed near terrain features; terrain control scores liferoot points.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control both central objectives.",
                "+2 VP if your liferoot terrain-control points exceed your opponent's."
            ),
            "Underdog may return slain models from units contesting terrain."),

        new Battleplan("Bountiful Equinox", "Table 2",
            "Three objective types placed symmetrically.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control 2 or more objectives.",
                "+2 VP if you control at least one of each objective type (Oakenbrow, Gnarlroot, Heartwood)."
            ),
            "Underdog heals all units contesting their chosen objective at end of turn."),

        new Battleplan("Lifecycle", "Table 2",
            "Two objectives; primary cycles each round (Round 1 both score, then Oakenbrow → Gnarlroot → Heartwood).",
            List.of(
                "Round 1 only: 4 VP if you control both objectives.",
                "Rounds 2–5: 2 VP for primary objective control.",
                "+1 VP per secondary objective you control.",
                "+2 VP if you control more objectives than your opponent."
            ),
            "Primary objective type rotates each round through Oakenbrow → Gnarlroot → Heartwood cycle."),

        new Battleplan("Creeping Corruption", "Table 2",
            "Standard objectives; corruption lines drawn between objectives each round.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control 2 or more objectives.",
                "+2 VP if you control more objectives than your opponent."
            ),
            "Underdog draws corruption lines between objectives to grant casting bonuses or deal mortal damage."),

        new Battleplan("Grasp of Thorns", "Table 2",
            "Standard objectives; thorns entangle units contesting objectives.",
            List.of(
                "5 VP if you control 1 or more objectives.",
                "+3 VP if you control 2 or more objectives.",
                "+2 VP if you control more objectives than your opponent."
            ),
            "Underdog entangles enemy units contesting objectives, preventing repositioning.")
    );

    public static Battleplan findByName(String name) {
        return GHB_2025_26.stream()
                .filter(b -> b.name().equals(name))
                .findFirst()
                .orElse(null);
    }
}
