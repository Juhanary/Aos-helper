package com.example.aoshelper.views.auth;

import com.example.aoshelper.service.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Vaatimus: Rekisteröitymissivu.
 */
@Route("register")
@PageTitle("Rekisteröidy | AoS Helper")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    public RegisterView(UserService userService) {
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        addClassName("register-view");

        H1 title = new H1("Luo uusi tunnus");
        Paragraph intro = new Paragraph("Rekisteröidy voidaksesi käyttää pisteenlaskuria ja muita ominaisuuksia.");

        TextField username = new TextField("Käyttäjätunnus");
        username.setMinLength(3);
        username.setMaxLength(50);
        username.setRequired(true);

        EmailField email = new EmailField("Sähköposti");
        email.setRequired(true);

        TextField displayName = new TextField("Nimimerkki");
        displayName.setRequired(true);

        TextField favoriteFaction = new TextField("Suosikki-faction");
        favoriteFaction.setRequired(true);

        PasswordField password = new PasswordField("Salasana (vähintään 8 merkkiä)");
        password.setMinLength(8);
        password.setRequired(true);

        PasswordField confirm = new PasswordField("Salasana uudelleen");
        confirm.setMinLength(8);
        confirm.setRequired(true);

        Button submit = new Button("Rekisteröidy");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClassNames(LumoUtility.Margin.Top.MEDIUM);
        submit.addClickListener(e -> {
            if (!password.getValue().equals(confirm.getValue())) {
                Notification.show("Salasanat eivät täsmää", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            try {
                userService.register(username.getValue(), password.getValue(), email.getValue(),
                        displayName.getValue(), favoriteFaction.getValue());
                Notification.show("Tunnus luotu! Voit kirjautua sisään.", 3000,
                        Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                UI.getCurrent().navigate("login");
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 4000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        FormLayout form = new FormLayout(username, email, displayName, favoriteFaction,
                password, confirm);
        form.setMaxWidth("520px");

        add(title, intro, form, submit);
    }
}
