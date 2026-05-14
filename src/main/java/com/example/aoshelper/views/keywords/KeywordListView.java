package com.example.aoshelper.views.keywords;

import com.example.aoshelper.domain.Keyword;
import com.example.aoshelper.domain.KeywordCategory;
import com.example.aoshelper.service.KeywordService;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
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
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "keywords", layout = MainLayout.class)
@PageTitle("Avainsanat | AoS Helper")
@RolesAllowed({"USER", "SUPER", "ADMIN"})
public class KeywordListView extends VerticalLayout {

    private final KeywordService keywordService;
    private final Grid<Keyword> grid = new Grid<>(Keyword.class, false);

    public KeywordListView(KeywordService keywordService) {
        this.keywordService = keywordService;
        setSizeFull();
        setPadding(true);

        H2 title = new H2("Avainsanat");

        Button add = new Button("Uusi avainsana", VaadinIcon.PLUS.create(),
                e -> openForm(new Keyword()));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        grid.addColumn(Keyword::getName).setHeader("Nimi").setSortable(true);
        grid.addColumn(k -> k.getCategory() != null ? k.getCategory().name() : "-")
                .setHeader("Kategoria").setSortable(true);
        grid.addColumn(Keyword::getIntroducedDate).setHeader("Esitelty").setSortable(true);
        grid.addColumn(k -> k.getIsCore() ? "Kyllä" : "Ei").setHeader("Core?");
        grid.addColumn(k -> k.getUnits().size()).setHeader("Yksiköitä");
        grid.addComponentColumn(this::actions).setHeader("Toiminnot");
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);

        refresh();
        add(title, add, grid);
    }

    private Component actions(Keyword k) {
        Button edit = new Button(VaadinIcon.EDIT.create(), e -> openForm(k));
        Button del = new Button(VaadinIcon.TRASH.create(), e -> {
            ConfirmDialog d = new ConfirmDialog("Poistetaanko avainsana?",
                    k.getName(), "Poista", ev -> {
                keywordService.delete(k);
                refresh();
                Notification.show("Poistettu");
            }, "Peruuta", ev -> {});
            d.setConfirmButtonTheme("error primary");
            d.open();
        });
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        return new HorizontalLayout(edit, del);
    }

    private void openForm(Keyword keyword) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(keyword.getId() == null ? "Uusi avainsana" : "Muokkaa: " + keyword.getName());

        TextField name = new TextField("Nimi");
        ComboBox<KeywordCategory> cat = new ComboBox<>("Kategoria");
        cat.setItems(KeywordCategory.values());
        DatePicker introduced = new DatePicker("Esitelty");
        Checkbox core = new Checkbox("Core?");
        TextArea desc = new TextArea("Kuvaus");
        desc.setMaxLength(500);

        Binder<Keyword> binder = new BeanValidationBinder<>(Keyword.class);
        binder.bind(name, "name");
        binder.bind(cat, "category");
        binder.bind(introduced, "introducedDate");
        binder.bind(core, "isCore");
        binder.bind(desc, "description");
        binder.readBean(keyword);

        FormLayout form = new FormLayout(name, cat, introduced, core, desc);

        Button save = new Button("Tallenna", e -> {
            try {
                binder.writeBean(keyword);
                keywordService.save(keyword);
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
        dialog.open();
    }

    private void refresh() {
        grid.setItems(keywordService.findAll());
    }
}
