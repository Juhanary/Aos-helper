package com.example.aoshelper.views.admin;

import com.example.aoshelper.domain.Role;
import com.example.aoshelper.domain.User;
import com.example.aoshelper.service.UserService;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

/** Admin panel – ADMIN role only. */
@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Admin | AoS Helper")
@RolesAllowed("ADMIN")
public class AdminView extends VerticalLayout {

    private final UserService userService;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public AdminView(UserService userService) {
        this.userService = userService;
        setSizeFull();
        setPadding(true);

        H2 title = new H2("Admin");
        Paragraph p = new Paragraph("User management – visible to ADMIN role only.");

        grid.addColumn(User::getUsername).setHeader("Username").setSortable(true);
        grid.addColumn(User::getDisplayName).setHeader("Display name");
        grid.addColumn(User::getEmail).setHeader("Email");
        grid.addColumn(u -> u.getRole().name()).setHeader("Role");
        grid.addColumn(u -> u.isEnabled() ? "yes" : "no").setHeader("Active");
        grid.addColumn(u -> u.getProfile() != null ? u.getProfile().getFavoriteFaction() : "-")
                .setHeader("Favourite faction");
        grid.addColumn(u -> u.getProfile() != null ? u.getProfile().getExperienceYears() + " yr" : "-")
                .setHeader("Experience");
        grid.addColumn(User::getCreatedDate).setHeader("Created");
        grid.addComponentColumn(this::actions).setHeader("Actions");
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);

        refresh();
        add(title, p, grid);
    }

    private Component actions(User u) {
        ComboBox<Role> roleCb = new ComboBox<>();
        roleCb.setItems(Role.values());
        roleCb.setValue(u.getRole());
        roleCb.addValueChangeListener(e -> {
            if (e.getValue() != null && e.getValue() != u.getRole()) {
                u.setRole(e.getValue());
                userService.save(u);
                Notification.show("Role updated");
            }
        });

        Button toggle = new Button(u.isEnabled() ? "Disable" : "Enable", ev -> {
            u.setEnabled(!u.isEnabled());
            userService.save(u);
            refresh();
        });
        toggle.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        return new HorizontalLayout(roleCb, toggle);
    }

    private void refresh() {
        grid.setItems(userService.findAll());
    }
}
