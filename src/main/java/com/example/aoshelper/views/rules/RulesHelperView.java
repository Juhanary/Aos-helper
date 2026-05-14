package com.example.aoshelper.views.rules;

import com.example.aoshelper.domain.Battleplan;
import com.example.aoshelper.domain.BattleTactic;
import com.example.aoshelper.domain.BattleTacticTier;
import com.example.aoshelper.repository.BattleTacticRepository;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Rules reference for AoS 4th Edition and GHB 2025-26.
 * Source: Wahapedia – wahapedia.ru/aos4/
 */
@Route(value = "rules", layout = MainLayout.class)
@PageTitle("Rules Helper | AoS Helper")
@AnonymousAllowed
public class RulesHelperView extends VerticalLayout {

    public RulesHelperView(BattleTacticRepository tacticRepo) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Rules Helper – Age of Sigmar 4th Edition & GHB 2025-26");
        title.addClassNames(LumoUtility.Margin.NONE);

        Paragraph source = new Paragraph(
                "Source: Wahapedia (wahapedia.ru/aos4/). " +
                "All rules text is from the Age of Sigmar 4th Edition Core Rules and " +
                "General's Handbook 2025-26.");
        source.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();

        tabs.add("Turn Structure", buildTurnTab());
        tabs.add("Scoring", buildScoringTab());
        tabs.add("Battle Tactics", buildTacticsTab(tacticRepo));
        tabs.add("Battleplans", buildBattleplansTab());
        tabs.add("Victory", buildVictoryTab());

        add(title, source, tabs);
    }

    // ── Tab 1: Turn Structure ─────────────────────────────────────────────

    private VerticalLayout buildTurnTab() {
        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        v.add(h3("Battle Structure"));
        v.add(bullets(
                "A battle consists of 5 battle rounds.",
                "Each battle round, both players take a turn.",
                "At the start of each battle round, players roll off. The winner chooses who takes the first turn.",
                "If a player takes the second turn in one round they may take a Double Turn – going first in the next round as well. A player who takes a Double Turn cannot complete any battle tactics that turn.",
                "A player who seizes the initiative cannot complete any battle tactics in that turn."
        ));

        v.add(h3("Turn Phases (in order)"));
        v.add(phaseGrid(new String[][]{
                {"1. Hero Phase",    "Use Heroic Actions, cast spells, say prayers, use command abilities that trigger in the Hero Phase."},
                {"2. Movement Phase","Move your units. A unit that Retreats can move out of combat but cannot shoot or charge later that turn."},
                {"3. Shooting Phase","Units not in combat may shoot. Engaged units (within 3\" of an enemy) cannot use ranged attacks."},
                {"4. Charge Phase",  "Declare charges (2D6\"). Roll must equal or exceed the distance to the nearest enemy model. A successful charge ends in base contact."},
                {"5. Combat Phase",  "All units fight. Active player picks first, then alternate. Units that charged fight first if they declared a charge."},
                {"6. End of Turn",   "Objective control is checked. Battle tactics are scored. Any end-of-turn abilities resolve."},
        }));

        v.add(h3("Objective Control"));
        v.add(bullets(
                "A player gains control of an objective if the sum of the Control characteristics of their contesting models exceeds that of their opponent.",
                "A model contests an objective if it is within its Combat Range of that objective marker.",
                "Once gained, an objective remains under your control until your opponent gains control of it.",
                "Terrain features use the same rules but do NOT remain under control – they are checked each turn.",
                "Each unit can only count its Control characteristic towards one objective (the nearest one)."
        ));

        return v;
    }

    // ── Tab 2: Scoring ────────────────────────────────────────────────────

    private VerticalLayout buildScoringTab() {
        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        v.add(h3("Two Sources of Victory Points"));
        v.add(bullets(
                "Primary scoring – Victory Points earned by controlling objectives. The exact amount varies by battleplan.",
                "Secondary scoring – Battle tactics. Each completed tactic scores 5 VP."
        ));

        v.add(h3("Primary Scoring"));
        v.add(infoBox(
                "Primary scoring is checked at the end of each player's turn.\n\n" +
                "Typical GHB 2025-26 primary scores (most battleplans):\n" +
                "  • 5 VP if you control 1 or more objectives.\n" +
                "  • +3 VP if you control 2 or more objectives.\n" +
                "  • +2 VP if you control more objectives than your opponent.\n\n" +
                "Some battleplans have asymmetric scoring by round (e.g. Passing Seasons scores\n" +
                "different objectives on odd vs even rounds). See the Battleplans tab for details.",
                "var(--lumo-primary-color-10pct)"));

        v.add(h3("Battle Tactics (Secondary Scoring)"));
        v.add(bullets(
                "During army composition, each player picks up to 2 battle tactics cards from the 6 available.",
                "Each card has 3 tactics in a fixed sequence: Affray → Strike → Domination.",
                "You must complete the Affray tactic before you can complete the Strike tactic, and the Strike before Domination.",
                "At the end of your turn you may complete one tactic from each of your chosen cards.",
                "Each completed tactic scores 5 VP.",
                "A player who takes a Double Turn (seizes initiative) cannot complete any tactics that turn.",
                "Maximum possible per turn: 2 cards × 1 tactic × 5 VP = 10 VP from tactics."
        ));

        v.add(h3("Sample game totals (reference only)"));
        v.add(infoBox(
                "Primary (e.g. 2 objectives/turn × 5 VP × 5 rounds × 2 turns = up to 100 VP)\n" +
                "Tactics (6 tactics × 5 VP = 30 VP maximum)\n\n" +
                "Typical competitive scores: 40–70 VP per player.\n" +
                "The margin between players matters more than the absolute total.",
                "var(--lumo-success-color-10pct)"));

        return v;
    }

    // ── Tab 3: Battle Tactics ─────────────────────────────────────────────

    private VerticalLayout buildTacticsTab(BattleTacticRepository repo) {
        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        v.add(h3("GHB 2025-26 Battle Tactic Cards"));
        v.add(new Paragraph(
                "There are 6 battle tactic cards. Each player chooses up to 2 before the game. " +
                "Tactics must be completed in order: Affray → Strike → Domination. " +
                "Every completed tactic awards 5 VP."));

        Map<Integer, List<BattleTactic>> byCard = repo.findAllByOrderByCardNumberAscTierAsc()
                .stream()
                .collect(Collectors.groupingBy(BattleTactic::getCardNumber,
                        TreeMap::new, Collectors.toList()));

        String[] emojis = {"🗡️", "⚡", "💎", "🔥", "🔭", "🌿"};
        String[] flavour = {
                "Fall upon the leaders of the foe without warning.",
                "Red must help green flourish.",
                "Plucked from branches.",
                "Use invigoration to overwhelm the enemy.",
                "Ensure the foe knows you brave their domains.",
                "Assemble at the heart of the field."
        };

        Accordion accordion = new Accordion();
        accordion.setWidthFull();

        for (Map.Entry<Integer, List<BattleTactic>> entry : byCard.entrySet()) {
            int num = entry.getKey();
            List<BattleTactic> tactics = entry.getValue();
            String cardName = tactics.isEmpty() ? "Card " + num : tactics.get(0).getCardName();
            String emoji = num >= 1 && num <= 6 ? emojis[num - 1] : "🎯";
            String flav = num >= 1 && num <= 6 ? flavour[num - 1] : "";

            VerticalLayout content = new VerticalLayout();
            content.setPadding(true);
            content.setSpacing(false);

            Paragraph flavorP = new Paragraph("\"" + flav + "\"");
            flavorP.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.TERTIARY);
            content.add(flavorP);

            for (BattleTactic t : tactics) {
                Div row = new Div();
                row.getStyle()
                        .set("display", "flex")
                        .set("gap", "10px")
                        .set("align-items", "flex-start")
                        .set("padding", "8px 0")
                        .set("border-bottom", "1px solid var(--lumo-contrast-10pct)");

                Span badge = new Span(t.getTier().getDisplayName());
                badge.getStyle()
                        .set("font-size", "0.7em")
                        .set("padding", "2px 7px")
                        .set("border-radius", "10px")
                        .set("font-weight", "bold")
                        .set("flex-shrink", "0")
                        .set("color", "white")
                        .set("background", tierColor(t.getTier()));

                VerticalLayout info = new VerticalLayout();
                info.setPadding(false);
                info.setSpacing(false);
                Span desc = new Span(t.getDescription());
                desc.addClassNames(LumoUtility.FontSize.SMALL);
                Span vp = new Span("5 VP");
                vp.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.FontWeight.BOLD);
                vp.getStyle().set("color", "var(--lumo-success-text-color)");
                info.add(desc, vp);

                row.add(badge, info);
                content.add(row);
            }

            accordion.add(emoji + "  Card " + num + ": " + cardName, content);
        }

        v.add(accordion);
        return v;
    }

    // ── Tab 4: Battleplans ────────────────────────────────────────────────

    private VerticalLayout buildBattleplansTab() {
        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        v.add(h3("GHB 2025-26 Battleplans"));
        v.add(new Paragraph(
                "There are 12 battleplans split across two tables. At matched play you roll or " +
                "agree on which table to use, then roll for a specific battleplan from that table. " +
                "All battleplans use Ghyranite objective markers."));

        v.add(infoBox(
                "All battleplans: battles last 5 rounds.\n" +
                "Underdog mechanic: the player with fewer VPs at the start of odd rounds gains a special ability.\n" +
                "Seize the Initiative: if a player takes a Double Turn they cannot complete battle tactics that turn.",
                "var(--lumo-contrast-5pct)"));

        Accordion accordion = new Accordion();
        accordion.setWidthFull();

        for (Battleplan bp : Battleplan.GHB_2025_26) {
            VerticalLayout content = new VerticalLayout();
            content.setPadding(true);
            content.setSpacing(false);

            addLabelRow(content, "Table", bp.table());
            addLabelRow(content, "Setup", bp.setup());

            Span scoringLabel = new Span("Primary scoring:");
            scoringLabel.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.SMALL);
            scoringLabel.getStyle().set("display", "block").set("margin-top", "6px");
            content.add(scoringLabel);

            UnorderedList scoringList = new UnorderedList();
            scoringList.getStyle().set("padding-left", "1.2em").set("margin", "2px 0 4px 0");
            for (String rule : bp.scoringRules()) {
                ListItem li = new ListItem(rule);
                li.addClassNames(LumoUtility.FontSize.SMALL);
                scoringList.add(li);
            }
            content.add(scoringList);

            addLabelRow(content, "Underdog special", bp.specialRule());

            accordion.add(bp.table() + " – " + bp.name(), content);
        }

        v.add(accordion);
        return v;
    }

    // ── Tab 5: Victory ────────────────────────────────────────────────────

    private VerticalLayout buildVictoryTab() {
        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        v.add(h3("Victory Conditions"));
        v.add(bullets(
                "Major Victory – you have 5 or more victory points than your opponent at the end of the battle.",
                "Minor Victory – you have fewer than 5 more victory points than your opponent.",
                "Draw – both players have the same number of victory points AND the same number of completed battle tactics.",
                "Tiebreaker – if VP are tied but tactics are unequal, the player who completed more tactics wins a Minor Victory."
        ));

        v.add(h3("Examples"));
        v.add(infoBox(
                "Player 1: 52 VP   |   Player 2: 46 VP\n" +
                "Difference: 6 VP → MAJOR VICTORY for Player 1\n\n" +
                "Player 1: 48 VP   |   Player 2: 44 VP\n" +
                "Difference: 4 VP → Minor Victory for Player 1\n\n" +
                "Player 1: 40 VP, 4 tactics   |   Player 2: 40 VP, 2 tactics\n" +
                "VP tied → Minor Victory for Player 1 (more tactics completed)",
                "var(--lumo-contrast-5pct)"));

        v.add(h3("Quick reference"));
        v.add(bullets(
                "± 5 or more VP = Major Victory.",
                "± 1–4 VP = Minor Victory.",
                "0 VP difference, same tactics = Draw.",
                "0 VP difference, more tactics = Minor Victory for the player with more.",
                "Some battleplans include bonus VP at battle end (e.g. Noxious Nexus: +10 VP for Heartwood) – always check your battleplan."
        ));

        v.add(h3("Useful links"));
        Anchor wahapedia = new Anchor("https://wahapedia.ru/aos4/", "Wahapedia – AoS 4th Edition");
        wahapedia.setTarget("_blank");
        wahapedia.addClassNames(LumoUtility.FontSize.SMALL);
        Anchor ghb = new Anchor("https://wahapedia.ru/aos4/the-rules/general-s-handbook-2025-26/",
                "General's Handbook 2025-26 on Wahapedia");
        ghb.setTarget("_blank");
        ghb.addClassNames(LumoUtility.FontSize.SMALL);
        VerticalLayout links = new VerticalLayout(wahapedia, ghb);
        links.setPadding(false);
        links.setSpacing(false);
        v.add(links);

        return v;
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private H3 h3(String text) {
        H3 h = new H3(text);
        h.addClassNames(LumoUtility.Margin.Bottom.XSMALL, LumoUtility.Margin.Top.MEDIUM,
                LumoUtility.FontSize.MEDIUM);
        return h;
    }

    private UnorderedList bullets(String... items) {
        UnorderedList ul = new UnorderedList();
        ul.getStyle().set("padding-left", "1.4em").set("margin", "0 0 4px 0");
        for (String item : items) {
            ListItem li = new ListItem(item);
            li.addClassNames(LumoUtility.FontSize.SMALL);
            ul.add(li);
        }
        return ul;
    }

    private Div infoBox(String text, String background) {
        Div box = new Div();
        box.getStyle()
                .set("background", background)
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("white-space", "pre-line")
                .set("font-size", "var(--lumo-font-size-s)");
        box.add(new Span(text));
        return box;
    }

    private Div phaseGrid(String[][] rows) {
        Div grid = new Div();
        grid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "auto 1fr")
                .set("gap", "4px 14px")
                .set("max-width", "620px");
        for (String[] row : rows) {
            Span key = new Span(row[0]);
            key.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.SMALL);
            Span val = new Span(row[1]);
            val.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);
            grid.add(key, val);
        }
        return grid;
    }

    private void addLabelRow(VerticalLayout parent, String label, String value) {
        Div row = new Div();
        row.getStyle().set("margin-bottom", "2px");
        Span lbl = new Span(label + ": ");
        lbl.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.SMALL);
        Span val = new Span(value);
        val.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);
        row.add(lbl, val);
        parent.add(row);
    }

    private String tierColor(BattleTacticTier tier) {
        return switch (tier) {
            case AFFRAY -> "#e67e22";
            case STRIKE -> "#2980b9";
            case DOMINATION -> "#8e44ad";
        };
    }
}
