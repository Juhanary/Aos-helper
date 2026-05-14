package com.example.aoshelper.views.search;

import com.example.aoshelper.domain.Faction;
import com.example.aoshelper.domain.GrandAlliance;
import com.example.aoshelper.domain.Keyword;
import com.example.aoshelper.domain.Unit;
import com.example.aoshelper.service.FactionService;
import com.example.aoshelper.service.UnitSearchService;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.stream.Collectors;

/**
 * Edistynyt haku Criteria API:lla.
 *
 * UI tarjoaa:
 *  - tekstihaku (LIKE) → osuu name + keyword.name (OR)
 *  - faction-suodatus (JOIN)
 *  - grand alliance -suodatus (relaation ominaisuus)
 *  - julkaisuajan väli (päivämäärähaku)
 *  - max-pisteet ja min-wounds (numeeriset)
 *
 * Vaatimus: ei pakottavia kenttiä - kaikki valinnaisia, predikaatti lisätään vain jos arvo annettu.
 */
@Route(value = "search", layout = MainLayout.class)
@PageTitle("Edistynyt haku | AoS Helper")
@AnonymousAllowed
public class AdvancedSearchView extends VerticalLayout {

    private final UnitSearchService searchService;

    public AdvancedSearchView(UnitSearchService searchService, FactionService factionService) {
        this.searchService = searchService;
        setSizeFull();
        setPadding(true);

        H2 title = new H2("Edistynyt haku");
        Paragraph hint = new Paragraph(
                "Hae yksiköitä useilla ehdoilla yhdellä kertaa. Tyhjät kentät jätetään ehdoissa pois.");
        hint.addClassNames(LumoUtility.TextColor.SECONDARY);

        TextField q = new TextField("Hakusana (osuu nimeen TAI avainsanaan)");
        q.setPlaceholder("esim. liber");
        q.setClearButtonVisible(true);

        ComboBox<Faction> factionCb = new ComboBox<>("Faction");
        factionCb.setItems(factionService.findAll());
        factionCb.setItemLabelGenerator(Faction::getName);
        factionCb.setClearButtonVisible(true);

        ComboBox<GrandAlliance> allianceCb = new ComboBox<>("Grand Alliance");
        allianceCb.setItems(GrandAlliance.values());
        allianceCb.setClearButtonVisible(true);

        DatePicker from = new DatePicker("Julkaistu alkaen");
        DatePicker to = new DatePicker("Julkaistu päättyen");

        IntegerField maxPoints = new IntegerField("Max pisteet");
        maxPoints.setStepButtonsVisible(true);
        IntegerField minWounds = new IntegerField("Min wounds");
        minWounds.setStepButtonsVisible(true);

        FormLayout form = new FormLayout(q, factionCb, allianceCb, from, to, maxPoints, minWounds);

        Grid<Unit> grid = new Grid<>(Unit.class, false);
        grid.addColumn(Unit::getName).setHeader("Nimi").setAutoWidth(true).setSortable(true);
        grid.addColumn(u -> u.getFaction() != null ? u.getFaction().getName() : "-").setHeader("Faction");
        grid.addColumn(u -> u.getFaction() != null ? u.getFaction().getGrandAlliance() : "-")
                .setHeader("Alliance");
        grid.addColumn(Unit::getPointsCost).setHeader("Pts").setSortable(true);
        grid.addColumn(Unit::getWounds).setHeader("W");
        grid.addColumn(u -> u.getKeywords().stream().map(Keyword::getName)
                .collect(Collectors.joining(", "))).setHeader("Keywords");
        grid.addColumn(Unit::getReleaseDate).setHeader("Released");

        Button searchBtn = new Button("Hae", VaadinIcon.SEARCH.create(), e -> {
            UnitSearchService.SearchCriteria c = new UnitSearchService.SearchCriteria();
            if (q.getValue() != null && !q.getValue().isBlank()) c.setQueryText(q.getValue());
            if (factionCb.getValue() != null) c.setFactionId(factionCb.getValue().getId());
            c.setGrandAlliance(allianceCb.getValue());
            c.setReleasedFrom(from.getValue());
            c.setReleasedTo(to.getValue());
            c.setMaxPoints(maxPoints.getValue());
            c.setMinWounds(minWounds.getValue());
            grid.setItems(searchService.search(c));
        });
        searchBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button clear = new Button("Tyhjennä", e -> {
            q.clear();
            factionCb.clear();
            allianceCb.clear();
            from.clear();
            to.clear();
            maxPoints.clear();
            minWounds.clear();
            grid.setItems();
        });

        HorizontalLayout actions = new HorizontalLayout(searchBtn, clear);

        add(title, hint, form, actions, grid);

        // alkulista: kaikki tulokset
        grid.setItems(searchService.search(new UnitSearchService.SearchCriteria()));
    }
}
