package com.example.aoshelper;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Sovelluksen pääluokka.
 * - @Push aktivoi Vaadin Server Pushin (vaatimus: Server Push).
 * - @Theme määrittää oman teeman "aoshelper" (tyylivaatimus: globaalit tyylit).
 * - @EnableJpaAuditing aktivoi Spring Data JPA -auditoinnin (vaatimus: Spring Auditing).
 */
@Push
@Theme("aoshelper")
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
