package com.example.aoshelper.views.error;

import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

/** Custom error view for insufficient permissions. */
@Route(value = "ei-oikeuksia", layout = MainLayout.class)
@PageTitle("Access Denied | AoS Helper")
@AnonymousAllowed
public class AccessDeniedView extends VerticalLayout {

    public AccessDeniedView() {
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setSizeFull();
        addClassName("access-denied-view");

        Icon icon = VaadinIcon.LOCK.create();
        icon.addClassNames(LumoUtility.IconSize.LARGE, LumoUtility.TextColor.ERROR);

        H1 title = new H1("Access Denied");
        Paragraph p = new Paragraph(
                "You do not have permission to view this page. " +
                "Ask an administrator to upgrade your role or return to the home page.");

        Button back = new Button("Back to home", e ->
                getUI().ifPresent(ui -> ui.navigate("")));
        back.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(icon, title, p, back);
    }
}
