package com.example.aoshelper.views.battle;

import com.example.aoshelper.domain.Battleplan;
import com.example.aoshelper.domain.BattleTactic;
import com.example.aoshelper.domain.BattleTacticTier;
import com.example.aoshelper.repository.BattleTacticRepository;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.*;
import java.util.stream.Collectors;

@Route(value = "calculator", layout = MainLayout.class)
@PageTitle("Score Tracker | AoS Helper")
@AnonymousAllowed
@CssImport("./styles/points-calculator.css")
public class PointsCalculatorView extends VerticalLayout {

    private static final int ROUNDS = 5;

    private final Map<Integer, List<BattleTactic>> tacticsByCard;

    public PointsCalculatorView(BattleTacticRepository repo) {
        this.tacticsByCard = repo.findAllByOrderByCardNumberAscTierAsc().stream()
                .collect(Collectors.groupingBy(BattleTactic::getCardNumber,
                        TreeMap::new, Collectors.toList()));

        addClassName("points-calculator-view");
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Score Tracker – GHB 2025-26");
        title.addClassNames(LumoUtility.Margin.NONE);

        Paragraph hint = new Paragraph(
                "Select a battleplan, then each player picks up to 2 battle tactic cards. " +
                "Enter primary VP each round and mark completed tactics (5 VP each). " +
                "Tactics must be completed in order: Affray → Strike → Domination.");
        hint.addClassNames(LumoUtility.TextColor.SECONDARY);

        // ── Battleplan selector (shared between both players) ──────────────

        ComboBox<Battleplan> battleplanBox = new ComboBox<>("Battleplan");
        battleplanBox.setItems(Battleplan.GHB_2025_26);
        battleplanBox.setItemLabelGenerator(b -> b.table() + " – " + b.name());
        battleplanBox.setWidth("340px");
        battleplanBox.setPlaceholder("Select battleplan…");

        Div battleplanInfo = new Div();
        battleplanInfo.addClassName("battleplan-info");
        battleplanInfo.getStyle()
                .set("background", "var(--lumo-primary-color-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("margin-top", "var(--lumo-space-s)")
                .set("display", "none");

        battleplanBox.addValueChangeListener(e -> {
            Battleplan bp = e.getValue();
            if (bp == null) {
                battleplanInfo.getStyle().set("display", "none");
                battleplanInfo.removeAll();
                return;
            }
            battleplanInfo.getStyle().set("display", "block");
            battleplanInfo.removeAll();

            Span bpName = new Span(bp.name() + " (" + bp.table() + ")");
            bpName.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.SMALL);

            Span setup = new Span("Setup: " + bp.setup());
            setup.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

            UnorderedList scoring = new UnorderedList();
            scoring.getStyle().set("padding-left", "1.2em").set("margin", "4px 0 0 0");
            for (String rule : bp.scoringRules()) {
                ListItem li = new ListItem(rule);
                li.addClassName(LumoUtility.FontSize.XSMALL.toString());
                scoring.add(li);
            }

            Span special = new Span("Special: " + bp.specialRule());
            special.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.TERTIARY);

            battleplanInfo.add(bpName, new Div(setup), scoring, new Div(special));
        });

        VerticalLayout battleplanSection = new VerticalLayout(battleplanBox, battleplanInfo);
        battleplanSection.setPadding(false);
        battleplanSection.setSpacing(false);

        // ── Player panels ──────────────────────────────────────────────────

        PlayerPanel p1 = new PlayerPanel("Player 1");
        PlayerPanel p2 = new PlayerPanel("Player 2");

        HorizontalLayout players = new HorizontalLayout(p1, p2);
        players.setWidthFull();
        players.setFlexGrow(1, p1, p2);
        players.addClassName("players-row");

        // ── Victory result ─────────────────────────────────────────────────

        Div victoryResult = new Div();
        victoryResult.addClassName("victory-result");
        victoryResult.getStyle()
                .set("text-align", "center")
                .set("padding", "var(--lumo-space-m)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("margin-top", "var(--lumo-space-m)");

        Runnable updateVictory = () -> {
            int vp1 = p1.totalVp();
            int vp2 = p2.totalVp();
            int diff = Math.abs(vp1 - vp2);
            String winner = vp1 > vp2 ? "Player 1" : vp2 > vp1 ? "Player 2" : null;
            String text;
            if (winner == null) {
                int t1 = p1.completedTactics();
                int t2 = p2.completedTactics();
                if (t1 != t2) {
                    text = "VP tied – " + (t1 > t2 ? "Player 1" : "Player 2")
                            + " wins Minor Victory (more tactics completed). "
                            + vp1 + " – " + vp2 + " VP";
                } else {
                    text = "Draw – " + vp1 + " VP vs " + vp2 + " VP, equal tactics.";
                }
            } else if (diff >= 5) {
                text = winner + " wins MAJOR VICTORY! (" + vp1 + " – " + vp2 + " VP, +" + diff + ")";
            } else {
                text = winner + " wins Minor Victory. (" + vp1 + " – " + vp2 + " VP, +" + diff + ")";
            }
            victoryResult.removeAll();
            victoryResult.add(new Span(text));
        };

        p1.setOnChange(updateVictory);
        p2.setOnChange(updateVictory);
        updateVictory.run();

        Button reset = new Button("Reset game", VaadinIcon.REFRESH.create(), e -> {
            p1.reset();
            p2.reset();
            battleplanBox.clear();
            updateVictory.run();
            Notification.show("Game reset", 1500, Notification.Position.BOTTOM_CENTER);
        });
        reset.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        add(title, hint, battleplanSection, players, victoryResult, reset);
    }

    // ══════════════════════════════════════════════════════════════════════
    // PlayerPanel
    // ══════════════════════════════════════════════════════════════════════

    class PlayerPanel extends VerticalLayout {

        private final H3 totalLabel;
        private final List<RoundRow> rounds = new ArrayList<>();
        private final List<CardTracker> cardTrackers = new ArrayList<>();
        private Runnable onChange = () -> {};

        PlayerPanel(String name) {
            addClassName("player-panel");
            setPadding(true);
            setSpacing(true);
            getStyle()
                    .set("background", "var(--lumo-base-color)")
                    .set("border", "2px solid var(--aos-accent)")
                    .set("border-radius", "var(--lumo-border-radius-l)")
                    .set("padding", "var(--lumo-space-m)");

            H3 nameH = new H3(name);
            nameH.addClassName("player-name");

            totalLabel = new H3("Total: 0 VP");
            totalLabel.addClassName("vp-total-headline");

            HorizontalLayout headerRow = new HorizontalLayout(nameH, totalLabel);
            headerRow.setWidthFull();
            headerRow.setAlignItems(FlexComponent.Alignment.CENTER);
            headerRow.expand(nameH);
            add(headerRow);

            // Card selection
            H4 cardTitle = new H4("Select battle tactic cards (max 2):");
            cardTitle.addClassNames(LumoUtility.Margin.Bottom.XSMALL, LumoUtility.Margin.Top.SMALL);
            add(cardTitle);

            HorizontalLayout cardRow = new HorizontalLayout();
            cardRow.getStyle().set("flex-wrap", "wrap");
            cardRow.setSpacing(true);

            for (Map.Entry<Integer, List<BattleTactic>> entry : tacticsByCard.entrySet()) {
                CardSelector selector = new CardSelector(entry.getKey(), entry.getValue());
                cardRow.add(selector);

                selector.setOnSelect(selected -> {
                    if (selected) {
                        long currentSelected = cardRow.getChildren()
                                .filter(c -> c instanceof CardSelector cs && cs.isSelected())
                                .count();
                        if (currentSelected > 2) {
                            selector.deselect();
                            Notification.show("You may select at most 2 cards.", 2000,
                                    Notification.Position.MIDDLE);
                            return;
                        }
                    }
                    rebuildTrackers(cardRow);
                    notifyChange();
                });
            }
            add(cardRow);

            Div trackerArea = new Div();
            trackerArea.addClassName("tracker-area");
            trackerArea.setWidthFull();
            add(trackerArea);

            H4 roundTitle = new H4("Primary VP per round:");
            roundTitle.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.XSMALL);
            add(roundTitle);

            for (int i = 1; i <= ROUNDS; i++) {
                RoundRow row = new RoundRow(i, this::notifyChange);
                rounds.add(row);
                add(row);
            }

            updateTotal();

            this.getElement().getNode().runWhenAttached(ui ->
                    rebuildTrackers(cardRow, trackerArea));
        }

        void setOnChange(Runnable r) { this.onChange = r; }

        void notifyChange() {
            updateTotal();
            onChange.run();
        }

        int totalVp() {
            int primary = rounds.stream().mapToInt(RoundRow::getPrimaryVp).sum();
            int tactics = cardTrackers.stream().mapToInt(CardTracker::completedVp).sum();
            return primary + tactics;
        }

        int completedTactics() {
            return cardTrackers.stream().mapToInt(CardTracker::completedCount).sum();
        }

        void reset() {
            rounds.forEach(r -> r.primaryField.setValue(0));
            cardTrackers.forEach(CardTracker::reset);
            updateTotal();
        }

        private void updateTotal() {
            totalLabel.setText("Total: " + totalVp() + " VP");
        }

        private void rebuildTrackers(HorizontalLayout cardRow) {
            getChildren()
                    .filter(c -> c instanceof Div d && d.hasClassName("tracker-area"))
                    .findFirst()
                    .ifPresent(area -> rebuildTrackers(cardRow, (Div) area));
        }

        private void rebuildTrackers(HorizontalLayout cardRow, Div area) {
            area.removeAll();
            cardTrackers.clear();

            List<Integer> selected = cardRow.getChildren()
                    .filter(c -> c instanceof CardSelector cs && cs.isSelected())
                    .map(c -> ((CardSelector) c).getCardNumber())
                    .collect(Collectors.toList());

            if (selected.isEmpty()) return;

            H4 tacticTitle = new H4("Your tactic cards:");
            tacticTitle.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.XSMALL);
            area.add(tacticTitle);

            HorizontalLayout trackerRow = new HorizontalLayout();
            trackerRow.getStyle().set("flex-wrap", "wrap");
            trackerRow.setSpacing(true);
            trackerRow.setWidthFull();

            for (int cardNum : selected) {
                List<BattleTactic> tactics = tacticsByCard.get(cardNum);
                if (tactics == null) continue;
                CardTracker tracker = new CardTracker(tactics, this::notifyChange);
                cardTrackers.add(tracker);
                trackerRow.add(tracker);
            }
            area.add(trackerRow);
            notifyChange();
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // CardSelector
    // ══════════════════════════════════════════════════════════════════════

    class CardSelector extends Div {

        private final int cardNumber;
        private boolean selected = false;
        private Runnable onSelect = () -> {};

        CardSelector(int cardNumber, List<BattleTactic> tactics) {
            this.cardNumber = cardNumber;
            addClassName("card-selector");
            getStyle()
                    .set("border", "2px solid var(--lumo-contrast-20pct)")
                    .set("border-radius", "var(--lumo-border-radius-m)")
                    .set("padding", "var(--lumo-space-s)")
                    .set("cursor", "pointer")
                    .set("min-width", "130px")
                    .set("user-select", "none");

            String cardName = tactics.isEmpty() ? "Card " + cardNumber : tactics.get(0).getCardName();
            Span emoji = new Span(cardEmoji(cardNumber));
            emoji.getStyle().set("font-size", "1.4em").set("display", "block").set("text-align", "center");
            Span name = new Span(cardName);
            name.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.XSMALL);
            name.getStyle().set("display", "block").set("text-align", "center");

            add(emoji, name);
            getElement().addEventListener("click", e -> toggle());
            getElement().setAttribute("tabindex", "0");
            getElement().addEventListener("keyup", e -> toggle()).setFilter("event.key === 'Enter'");
        }

        void setOnSelect(java.util.function.Consumer<Boolean> listener) {
            this.onSelect = () -> listener.accept(selected);
        }

        boolean isSelected() { return selected; }
        int getCardNumber() { return cardNumber; }

        void deselect() {
            selected = false;
            applyStyle();
        }

        private void toggle() {
            selected = !selected;
            applyStyle();
            onSelect.run();
        }

        private void applyStyle() {
            if (selected) {
                getStyle().set("border-color", "var(--lumo-primary-color)")
                        .set("background", "var(--lumo-primary-color-10pct)");
            } else {
                getStyle().set("border-color", "var(--lumo-contrast-20pct)")
                        .set("background", "");
            }
        }

        private String cardEmoji(int n) {
            return switch (n) {
                case 1 -> "🗡️";
                case 2 -> "⚡";
                case 3 -> "💎";
                case 4 -> "🔥";
                case 5 -> "🔭";
                case 6 -> "🌿";
                default -> "🎯";
            };
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // CardTracker
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Shows 3 toggle buttons (one per tactic: Affray / Strike / Domination).
     * Each tactic is independent – click to mark done (5 VP), click again to undo.
     */
    class CardTracker extends VerticalLayout {

        private final List<BattleTactic> tactics;
        private final boolean[] done;
        private final Runnable onChange;

        CardTracker(List<BattleTactic> tactics, Runnable onChange) {
            this.tactics = tactics;
            this.done = new boolean[tactics.size()];
            this.onChange = onChange;
            addClassName("card-tracker");
            setPadding(true);
            setSpacing(false);
            getStyle()
                    .set("border", "1px solid var(--lumo-contrast-20pct)")
                    .set("border-radius", "var(--lumo-border-radius-m)")
                    .set("min-width", "210px")
                    .set("max-width", "300px");

            buildRows();
        }

        private void buildRows() {
            String name = tactics.isEmpty() ? "?" : tactics.get(0).getCardName();
            Span title = new Span(name);
            title.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.SMALL);
            title.getStyle().set("display", "block").set("margin-bottom", "6px");
            add(title);

            for (int i = 0; i < tactics.size(); i++) {
                add(buildToggleRow(tactics.get(i), i));
            }
        }

        private Div buildToggleRow(BattleTactic t, int index) {
            Div row = new Div();
            row.addClassName("tactic-toggle-row");
            row.getStyle()
                    .set("display", "flex")
                    .set("align-items", "center")
                    .set("gap", "8px")
                    .set("padding", "5px 0")
                    .set("border-bottom", "1px solid var(--lumo-contrast-10pct)")
                    .set("cursor", "pointer")
                    .set("user-select", "none");

            Span check = new Span(done[index] ? "✔" : "○");
            check.getStyle()
                    .set("font-size", "1em")
                    .set("width", "20px")
                    .set("text-align", "center")
                    .set("flex-shrink", "0")
                    .set("color", done[index] ? "var(--lumo-success-text-color)" : "var(--lumo-secondary-text-color)");

            Span tierBadge = new Span(t.getTier().getDisplayName());
            tierBadge.getStyle()
                    .set("font-size", "0.62em")
                    .set("padding", "1px 5px")
                    .set("border-radius", "8px")
                    .set("font-weight", "bold")
                    .set("flex-shrink", "0")
                    .set("color", "white")
                    .set("background", tierColor(t.getTier()))
                    .set("opacity", done[index] ? "0.6" : "1");

            Span desc = new Span(t.getDescription());
            desc.addClassNames(LumoUtility.FontSize.XSMALL);
            desc.getStyle()
                    .set("flex", "1")
                    .set("text-decoration", done[index] ? "line-through" : "none")
                    .set("color", done[index] ? "var(--lumo-secondary-text-color)" : "inherit");

            row.add(check, tierBadge, desc);

            Runnable toggle = () -> {
                done[index] = !done[index];
                check.setText(done[index] ? "✔" : "○");
                check.getStyle().set("color", done[index]
                        ? "var(--lumo-success-text-color)" : "var(--lumo-secondary-text-color)");
                tierBadge.getStyle().set("opacity", done[index] ? "0.6" : "1");
                desc.getStyle()
                        .set("text-decoration", done[index] ? "line-through" : "none")
                        .set("color", done[index] ? "var(--lumo-secondary-text-color)" : "inherit");
                onChange.run();
            };

            row.getElement().addEventListener("click", e -> toggle.run());
            row.getElement().setAttribute("tabindex", "0");
            row.getElement().addEventListener("keyup", e -> toggle.run())
                    .setFilter("event.key === 'Enter' || event.key === ' '");

            return row;
        }

        int completedVp() {
            int count = 0;
            for (boolean b : done) if (b) count++;
            return count * 5;
        }

        int completedCount() {
            int count = 0;
            for (boolean b : done) if (b) count++;
            return count;
        }

        void reset() {
            java.util.Arrays.fill(done, false);
            removeAll();
            buildRows();
        }

        private String tierColor(BattleTacticTier tier) {
            return switch (tier) {
                case AFFRAY -> "#e67e22";
                case STRIKE -> "#2980b9";
                case DOMINATION -> "#8e44ad";
            };
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // RoundRow
    // ══════════════════════════════════════════════════════════════════════

    class RoundRow extends HorizontalLayout {

        private final IntegerField primaryField;

        RoundRow(int round, Runnable onChange) {
            addClassName("round-row");
            setAlignItems(FlexComponent.Alignment.CENTER);
            setSpacing(true);
            setPadding(false);

            Span label = new Span("Round " + round + " primary:");
            label.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.FontWeight.SEMIBOLD);
            label.getStyle().set("min-width", "140px");

            primaryField = new IntegerField();
            primaryField.setValue(0);
            primaryField.setMin(0);
            primaryField.setMax(50);
            primaryField.setStepButtonsVisible(true);
            primaryField.setWidth("120px");
            primaryField.addClassName("primary-vp-field");
            primaryField.addValueChangeListener(e -> onChange.run());

            Span vpTag = new Span("VP");
            vpTag.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);

            add(label, primaryField, vpTag);
        }

        int getPrimaryVp() {
            Integer v = primaryField.getValue();
            return v == null ? 0 : v;
        }
    }
}
