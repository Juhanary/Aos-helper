package com.example.aoshelper.views.home;

import com.example.aoshelper.i18n.LocaleService;
import com.example.aoshelper.views.MainLayout;
import com.example.aoshelper.views.battle.PointsCalculatorView;
import com.example.aoshelper.views.rules.RulesHelperView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.Locale;

/** Home view – public, localised (FI/EN). */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Home | AoS Helper")
@AnonymousAllowed
public class HomeView extends VerticalLayout {

    private final LocaleService locale;

    public HomeView(LocaleService localeService) {
        this.locale = localeService;
        addClassName("home-view"); // näkymäkohtainen CSS

        addClassNames(
                LumoUtility.Padding.LARGE,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.TextColor.BODY
        );
        getStyle().set("max-width", "1100px").set("margin", "1.5rem auto");

        Select<Locale> langSelect = new Select<>();
        langSelect.setLabel(locale.t("home.lang.label"));
        langSelect.setItems(LocaleService.SUPPORTED);
        langSelect.setItemLabelGenerator(l -> {
            if (l == null) return "";
            return "fi".equals(l.getLanguage()) ? "Suomi" : "English";
        });

        Locale current = UI.getCurrent().getLocale();
        Locale match = LocaleService.SUPPORTED.stream()
                .filter(l -> l.getLanguage().equals(current.getLanguage()))
                .findFirst()
                .orElse(LocaleService.SUPPORTED.get(0));
        langSelect.setValue(match);

        langSelect.addValueChangeListener(e -> {
            if (e.getValue() != null && !e.getValue().equals(match)) {
                locale.setLocale(e.getValue());
                UI.getCurrent().getPage().reload();
            }
        });
        langSelect.addClassName(LumoUtility.Margin.Bottom.MEDIUM);

        H1 title = new H1(locale.t("home.title"));
        title.addClassNames(LumoUtility.FontSize.XXXLARGE, LumoUtility.Margin.Bottom.SMALL);

        Paragraph lead = new Paragraph(locale.t("home.lead"));
        lead.addClassName("home-lead");
        lead.getStyle().set("max-width", "60ch").set("font-size", "var(--lumo-font-size-l)");

        HorizontalLayout cards = new HorizontalLayout(
                buildCard(VaadinIcon.CALC, locale.t("home.feature.calc.title"),
                        locale.t("home.feature.calc.desc"), () -> UI.getCurrent().navigate(PointsCalculatorView.class)),
                buildCard(VaadinIcon.BOOK, locale.t("home.feature.rules.title"),
                        locale.t("home.feature.rules.desc"), () -> UI.getCurrent().navigate(RulesHelperView.class))
        );
        cards.setWidthFull();

        Button toCalc = new Button(locale.t("home.cta"), VaadinIcon.CALC.create(),
                e -> UI.getCurrent().navigate(PointsCalculatorView.class));
        toCalc.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        toCalc.addClassName("primary-cta");

        add(langSelect, title, lead, cards, toCalc);
    }

    private VerticalLayout buildCard(VaadinIcon icon, String title, String desc, Runnable action) {
        Icon i = icon.create();
        i.addClassNames(LumoUtility.IconSize.LARGE, LumoUtility.TextColor.PRIMARY);
        H3 t = new H3(title);
        t.addClassNames(LumoUtility.Margin.NONE);
        Paragraph p = new Paragraph(desc);
        p.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.Margin.NONE);
        Span hint = new Span("→");
        hint.addClassName("card-arrow");

        VerticalLayout card = new VerticalLayout(i, t, p, hint);
        card.addClassName("feature-card"); // CSS-luokka: hover, focus, transition
        card.setSpacing(false);
        card.setPadding(true);
        card.getElement().getStyle()
                .set("cursor", "pointer")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-10pct)");
        card.getElement().setAttribute("tabindex", "0");
        card.getElement().addEventListener("click", e -> action.run());
        card.getElement().addEventListener("keyup", e -> action.run())
                .setFilter("event.key === 'Enter'");
        return card;
    }
}
