package com.example.aoshelper.views;

import com.example.aoshelper.security.SecurityService;
import com.example.aoshelper.views.admin.AdminView;
import com.example.aoshelper.views.auth.LoginView;
import com.example.aoshelper.views.battle.PointsCalculatorView;
import com.example.aoshelper.views.home.HomeView;
import com.example.aoshelper.views.rules.RulesHelperView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.theme.lumo.LumoUtility;

/** Sovelluksen pääulkoasu – header, SideNav, footer. */
public class MainLayout extends AppLayout {

    private final SecurityService securityService;

    public MainLayout(SecurityService securityService) {
        this.securityService = securityService;
        setPrimarySection(Section.DRAWER);
        addToNavbar(true, createHeader());
        addToDrawer(createDrawer());
    }

    /** Header: DrawerToggle, logo+nimi, käyttäjäkortti, logout. */
    private Header createHeader() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu");

        Icon logo = VaadinIcon.BOOKMARK.create();
        logo.addClassNames(LumoUtility.IconSize.MEDIUM, LumoUtility.TextColor.PRIMARY);

        H1 appName = new H1("AoS Helper");
        appName.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE,
                LumoUtility.FontWeight.SEMIBOLD);

        HorizontalLayout brand = new HorizontalLayout(logo, appName);
        brand.setAlignItems(HorizontalLayout.Alignment.CENTER);
        brand.setSpacing(true);

        HorizontalLayout userBox = new HorizontalLayout();
        userBox.setAlignItems(HorizontalLayout.Alignment.CENTER);
        userBox.setSpacing(true);

        securityService.getAuthenticatedUser().ifPresentOrElse(user -> {
            Span userTag = new Span(VaadinIcon.USER.create(), new Span(" " + user.getUsername()));
            userTag.addClassName("app-user-tag");
            Button logout = new Button("Sign out", VaadinIcon.SIGN_OUT.create(),
                    e -> UI.getCurrent().getPage().setLocation("/logout"));
            logout.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            userBox.add(userTag, logout);
        }, () -> {
            Button login = new Button("Sign in", VaadinIcon.SIGN_IN.create(),
                    e -> getUI().ifPresent(ui -> ui.navigate(LoginView.class)));
            login.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            userBox.add(login);
        });

        HorizontalLayout headerLayout = new HorizontalLayout(toggle, brand, userBox);
        headerLayout.setWidthFull();
        headerLayout.setAlignItems(HorizontalLayout.Alignment.CENTER);
        headerLayout.expand(brand);
        headerLayout.addClassNames(LumoUtility.Padding.Horizontal.MEDIUM,
                LumoUtility.Padding.Vertical.SMALL,
                LumoUtility.BoxShadow.SMALL);
        headerLayout.addClassName("app-header");

        Header header = new Header(headerLayout);
        header.setWidthFull();
        return header;
    }

    /** Drawer: navigointi + footer. */
    private VerticalLayout createDrawer() {
        H4 navTitle = new H4("Navigation");
        navTitle.addClassNames(LumoUtility.Margin.NONE, LumoUtility.Padding.Horizontal.MEDIUM,
                LumoUtility.Padding.Top.MEDIUM, LumoUtility.TextColor.SECONDARY);

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Home", HomeView.class, VaadinIcon.HOME.create()));
        nav.addItem(new SideNavItem("Score Tracker", PointsCalculatorView.class,
                VaadinIcon.CALC.create()));
        nav.addItem(new SideNavItem("Rules Helper", RulesHelperView.class,
                VaadinIcon.BOOK.create()));
        nav.addItem(new SideNavItem("Admin", AdminView.class, VaadinIcon.COG.create()));

        Scroller scroller = new Scroller(nav);
        scroller.setClassName(LumoUtility.Padding.SMALL);

        Footer footer = createFooter();

        VerticalLayout drawer = new VerticalLayout(navTitle, scroller, footer);
        drawer.setSizeFull();
        drawer.setPadding(false);
        drawer.setSpacing(false);
        drawer.expand(scroller);
        return drawer;
    }

    private Footer createFooter() {
        Span credit = new Span("© 2026 Juhana Rytkönen");
        Span sep1 = new Span(" • ");
        Anchor githubLink = new Anchor("https://github.com/", "GitHub");
        githubLink.setTarget("_blank");
        Span sep2 = new Span(" • ");
        Anchor wahapediaLink = new Anchor("https://wahapedia.ru/aos4/the-rules/", "Wahapedia");
        wahapediaLink.setTarget("_blank");

        HorizontalLayout footerRow = new HorizontalLayout(credit, sep1, githubLink, sep2, wahapediaLink);
        footerRow.setSpacing(false);
        footerRow.setAlignItems(HorizontalLayout.Alignment.CENTER);

        Footer footer = new Footer(footerRow);
        footer.addClassName("app-footer");
        return footer;
    }
}
