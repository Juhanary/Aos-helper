package com.example.aoshelper.views.factions;

import com.example.aoshelper.domain.Faction;
import com.example.aoshelper.domain.GrandAlliance;
import com.example.aoshelper.service.FactionService;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

/**
 * Faction-entiteetin listaus + CRUD.
 * Listaussivulla näytetään 1:N -relaation toinen pää (yksiköiden määrä) - vaatimus.
 */
@Route(value = "factions", layout = MainLayout.class)
@PageTitle("Fraktiot | AoS Helper")
@PermitAll
public class FactionListView extends VerticalLayout {

    private final FactionService factionService;
    private final Grid<Faction> grid = new Grid<>(Faction.class, false);

    public FactionListView(FactionService factionService) {
        this.factionService = factionService;
        setSizeFull();
        setPadding(true);

        H2 title = new H2("Fraktiot");

        Button addBtn = new Button("Uusi faction", VaadinIcon.PLUS.create(),
                e -> openForm(new Faction()));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        grid.addColumn(Faction::getName).setHeader("Nimi").setSortable(true).setAutoWidth(true);
        grid.addColumn(f -> f.getGrandAlliance() != null ? f.getGrandAlliance().name() : "-")
                .setHeader("Grand Alliance").setSortable(true);
        grid.addColumn(Faction::getBattleTraitName).setHeader("Battle Trait").setAutoWidth(true);
        grid.addColumn(Faction::getReleaseDate).setHeader("Julkaistu").setSortable(true);
        // 1:N relaation näkyminen listassa: yksiköiden lukumäärä per faction
        grid.addColumn(f -> f.getUnits() == null ? 0 : f.getUnits().size())
                .setHeader("Yksiköitä").setSortable(true);
        grid.addComponentColumn(this::buildActions).setHeader("Toiminnot").setAutoWidth(true);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);

        refresh();

        add(title, addBtn, grid);
    }

    private Component buildActions(Faction f) {
        Button edit = new Button(VaadinIcon.EDIT.create(), e -> openForm(f));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Button del = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(f));
        del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        return new HorizontalLayout(edit, del);
    }

    private void confirmDelete(Faction f) {
        ConfirmDialog d = new ConfirmDialog(
                "Poista faction?",
                "Haluatko varmasti poistaa fraktion " + f.getName() + "? Toiminto poistaa myös sen yksiköt.",
                "Poista", e -> {
                    factionService.delete(f);
                    Notification.show("Poistettu");
                    refresh();
                }, "Peruuta", e -> {});
        d.setConfirmButtonTheme("error primary");
        d.open();
    }

    private void openForm(Faction faction) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(faction.getId() == null ? "Uusi faction" : "Muokkaa: " + faction.getName());

        TextField name = new TextField("Nimi");
        ComboBox<GrandAlliance> grandAlliance = new ComboBox<>("Grand Alliance");
        grandAlliance.setItems(GrandAlliance.values());
        TextField trait = new TextField("Battle Trait");
        DatePicker released = new DatePicker("Julkaistu");
        TextArea desc = new TextArea("Kuvaus");
        desc.setMaxLength(1000);

        FormLayout form = new FormLayout(name, grandAlliance, trait, released, desc);

        Binder<Faction> binder = new BeanValidationBinder<>(Faction.class);
        binder.bind(name, "name");
        binder.bind(grandAlliance, "grandAlliance");
        binder.bind(trait, "battleTraitName");
        binder.bind(released, "releaseDate");
        binder.bind(desc, "description");
        binder.readBean(faction);

        Button save = new Button("Tallenna", e -> {
            try {
                binder.writeBean(faction);
                factionService.save(faction);
                Notification.show("Tallennettu");
                refresh();
                dialog.close();
            } catch (Exception ex) {
                Notification.show("Tarkista kentät: " + ex.getMessage(), 3000,
                        Notification.Position.MIDDLE);
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancel = new Button("Peruuta", e -> dialog.close());

        dialog.add(form);
        dialog.getFooter().add(cancel, save);
        dialog.setWidth("520px");
        dialog.open();
    }

    private void refresh() {
        grid.setItems(factionService.findAll());
    }
}
