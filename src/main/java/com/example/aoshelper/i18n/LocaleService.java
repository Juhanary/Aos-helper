package com.example.aoshelper.i18n;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Lokalisointiapu. Vaatimus: lokalisointi vähintään yhdelle sivulle (FI/EN).
 */
@Component
@VaadinSessionScope
public class LocaleService {

    public static final List<Locale> SUPPORTED = List.of(new Locale("fi"), Locale.ENGLISH);

    private final MessageSource messageSource;

    public LocaleService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String t(String key, Object... args) {
        Locale loc = currentLocale();
        return messageSource.getMessage(key, args, key, loc);
    }

    public Locale currentLocale() {
        if (UI.getCurrent() != null && UI.getCurrent().getLocale() != null) {
            return UI.getCurrent().getLocale();
        }
        return new Locale("fi");
    }

    public void setLocale(Locale locale) {
        if (UI.getCurrent() != null) {
            UI.getCurrent().setLocale(locale);
        }
        if (VaadinSession.getCurrent() != null) {
            VaadinSession.getCurrent().setLocale(locale);
        }
    }
}
