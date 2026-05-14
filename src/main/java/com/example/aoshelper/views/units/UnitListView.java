package com.example.aoshelper.views.units;

import com.example.aoshelper.domain.Faction;
import com.example.aoshelper.domain.Keyword;
import com.example.aoshelper.domain.Unit;
import com.example.aoshelper.service.FactionService;
import com.example.aoshelper.service.KeywordService;
import com.example.aoshelper.service.UnitCsvService;
import com.example.aoshelper.service.UnitService;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.context.event.EventListener;

import java.util.HashSet;
import java.util.stream.Collectors;

/**
 * Yksiköiden listaus.
 * Vaatimus: M:N -relaation näkyminen listalla (avainsanat).
 * Vaatimus: super- ja user-roolit pääsevät, admin myös.
 * Vaatimus: Vaadin Server Push - kuunnellaan UnitChangedEvent:iä ja päivitetään lista.
 */
@Route(value = "units", layout = MainLayout.class)
@PageTitle("Yksiköt | AoS Helper")
@RolesAllowed({"USER", "SUPER", "ADMIN"})
@SpringComponent
@UIScope
public class UnitListView extends VerticalLayout {

    private final UnitService unitService;
    private final FactionService factionService;
    private final KeywordService keywordService;
    private final UnitCsvService csvService;
    private final Grid<Unit> grid = new Grid<>(Unit.class, false);

    public UnitListView(UnitService unitService, FactionService factionService,
                        KeywordService keywordService, UnitCsvService csvService) {
        this.unitService = unitService;
        this.factionService = factionService;
        this.keywordService = keywordService;
        this.csvService = csvService;
        setSizeFull();
        setPadding(true);

        H2 title = new H2("Yksiköt");

        Button addBtn = new Button("Uusi yksikkö", VaadinIcon.PLUS.create(),
                e -> openForm(new Unit()));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // CSV-vienti (vaatimus 6.9)
        StreamResource csv = new StreamResource("units.csv",
                () -> csvService.toCsv(unitService.findAll()));
        Anchor exportLink = new Anchor(csv, "");
        Button exportBtn = new Button("Vie CSV", VaadinIcon.DOWNLOAD.create());
        exportBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        exportLink.add(exportBtn);
        exportLink.getElement().setAttribute("download", true);

        HorizontalLayout topBar = new HorizontalLayout(addBtn, exportLink);
        topBar.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);

        grid.addColumn(Unit::getName).setHeader("Nimi").setSortable(true).setAutoWidth(true);
        grid.addColumn(u -> u.getFaction() != null ? u.getFaction().getName() : "-")
                .setHeader("Faction").setSortable(true);
        grid.addColumn(Unit::getPointsCost).setHeader("Pisteet").setSortable(true);
        grid.addColumn(Unit::getMove).setHeader("Move");
        grid.addColumn(Unit::getWounds).setHeader("Wounds").setSortable(true);
        grid.addColumn(Unit::getSave).setHeader("Save+");
        // M:N -relaation näkyminen: avainsanat
        grid.addColumn(u -> u.getKeywords().stream()
                        .map(Keyword::getName).collect(Collectors.joining(", ")))
                .setHeader("Keywords");
        grid.addColumn(Unit::getReleaseDate).setHeader("Julkaistu");
        grid.addComponentColumn(this::buildActions).setHeader("Toiminnot").setAutoWidth(true);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);

        refresh();

        add(title, topBar, grid);
    }

    private Component buildActions(Unit u) {
        Button edit = new Button(VaadinIcon.EDIT.create(), e -> openForm(u));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Button del = new Button(VaadinIcon.TRASH.create(), e -> {
            ConfirmDialog d = new ConfirmDialog("Poista yksikkö?",
                    "Poistetaanko " + u.getName() + "?", "Poista", ev -> {
                unitService.delete(u);
                Notification.show("Poistettu");
                refresh();
            }, "Peruuta", ev -> {});
            d.setConfirmButtonTheme("error primary");
            d.open();
        });
        del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        return new HorizontalLayout(edit, del);
    }

    private void openForm(Unit unit) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(unit.getId() == null ? "Uusi yksikkö" : "Muokkaa: " + unit.getName());

        TextField name = new TextField("Nimi");
        IntegerField points = new IntegerField("Pisteet");
        IntegerField move = new IntegerField("Move");
        IntegerField wounds = new IntegerField("Wounds");
        IntegerField save = new IntegerField("Save+ (1-7)");
        DatePicker released = new DatePicker("Julkaistu");

        ComboBox<Faction> factionCb = new ComboBox<>("Faction");
        factionCb.setItems(factionService.findAll());
        factionCb.setItemLabelGenerator(Faction::getName);

        MultiSelectComboBox<Keyword> kwCb = new MultiSelectComboBox<>("Avainsanat (M:N)");
        kwCb.setItems(keywordService.findAll());
        kwCb.setItemLabelGenerator(Keyword::getName);

        Binder<Unit> binder = new BeanValidationBinder<>(Unit.class);
        binder.bind(name, "name");
        binder.bind(points, "pointsCost");
        binder.bind(move, "move");
        binder.bind(wounds, "wounds");
        binder.bind(save, "save");
        binder.bind(released, "releaseDate");
        binder.bind(factionCb, "faction");
        binder.forField(kwCb).bind(
                u -> u.getKeywords() == null ? new HashSet<>() : new HashSet<>(u.getKeywords()),
                (u, v) -> u.setKeywords(new HashSet<>(v))
        );
        binder.readBean(unit);

        FormLayout form = new FormLayout(name, factionCb, points, move, wounds, save, released, kwCb);

        Button saveBtn = new Button("Tallenna", e -> {
            try {
                binder.writeBean(unit);
                unitService.save(unit);
                Notification.show("Tallennettu");
                refresh();
                dialog.close();
            } catch (Exception ex) {
                Notification.show("Tarkista kentät: " + ex.getMessage(), 3000,
                        Notification.Position.MIDDLE);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Peruuta", e -> dialog.close());

        dialog.add(form);
        dialog.getFooter().add(cancel, saveBtn);
        dialog.setWidth("640px");
        dialog.open();
    }

    /**
     * Server Push -kuuntelija: kun jossain päivitetään yksikköä, lista päivittyy myös tällä
     * näkymällä vaikka käyttäjä ei klikkaisi mitään.
     * Vaatimus: Vaadin Server Push.
     */
    @EventListener
    public void onUnitChanged(UnitService.UnitChangedEvent ev) {
        getUI().ifPresent(ui -> {
            if (ui.getSession() != null) {
                ui.access(this::refresh);
            }
        });
    }

    private void refresh() {
        grid.setItems(unitService.findAll());
    }
}
