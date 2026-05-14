package com.example.aoshelper.views.auth;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Kirjaudu | AoS Helper")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        addClassName("login-view");

        LoginI18n i18n = LoginI18n.createDefault();
        i18n.getForm().setTitle("Kirjautuminen");
        i18n.getForm().setUsername("Käyttäjätunnus");
        i18n.getForm().setPassword("Salasana");
        i18n.getForm().setSubmit("Kirjaudu sisään");
        i18n.getForm().setForgotPassword("Salasana unohtui?");
        i18n.getErrorMessage().setTitle("Virhe");
        i18n.getErrorMessage().setMessage("Tarkista käyttäjätunnus ja salasana.");
        loginForm.setI18n(i18n);

        // Spring Security:n oletus-login-URL on POST /login. Asetetaan absoluuttinen polku
        // välttääksemme relatiivisen URL:n aiheuttaman loopin.
        loginForm.setAction("/login");
        loginForm.setForgotPasswordButtonVisible(false);

        H1 title = new H1("Age of Sigmar Helper");
        Paragraph hint = new Paragraph("Demo-tunnukset: admin/admin123, super/super123, user/user123");

        Anchor register = new Anchor("register", "Luo uusi tunnus");

        add(title, hint, loginForm, register);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            loginForm.setError(true);
        }
    }
}
