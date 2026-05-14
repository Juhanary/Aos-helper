package com.example.aoshelper.security;

import com.example.aoshelper.views.auth.LoginView;
import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Spring Security -konfiguraatio.
 * Vaatimus: Spring Security käyttöönotto + Vaadin-integraatio.
 * Vaatimus: salasanat HASH:ina (BCrypt).
 * Vaatimus: roolipohjainen pääsynvalvonta.
 */
@Configuration
public class SecurityConfig extends VaadinWebSecurity {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // Julkiset reitit ja resurssit ENNEN super.configure-kutsua
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(AntPathRequestMatcher.antMatcher("/h2-console/**")).permitAll()
                .requestMatchers(AntPathRequestMatcher.antMatcher("/images/**")).permitAll()
                .requestMatchers(AntPathRequestMatcher.antMatcher("/icons/**")).permitAll()
                .requestMatchers(AntPathRequestMatcher.antMatcher("/line-awesome/**")).permitAll()
                .requestMatchers(AntPathRequestMatcher.antMatcher("/uploads/**")).permitAll()
                .requestMatchers(AntPathRequestMatcher.antMatcher("/register")).permitAll()
                .requestMatchers(AntPathRequestMatcher.antMatcher("/ei-oikeuksia")).permitAll()
                .requestMatchers(AntPathRequestMatcher.antMatcher("/.well-known/**")).permitAll()
        );
        // Salli H2-konsolin frame-rendaus + ohita CSRF konsolille
        http.headers(h -> h.frameOptions(f -> f.sameOrigin()));
        http.csrf(csrf -> csrf.ignoringRequestMatchers(
                AntPathRequestMatcher.antMatcher("/h2-console/**")));

        super.configure(http);
        setLoginView(http, LoginView.class);
        // Mahdollistetaan logout myös GET-pyynnöllä (MainLayoutin setLocation("/logout"))
        http.logout(logout -> logout.logoutRequestMatcher(AntPathRequestMatcher.antMatcher("/logout")));
    }

    /** Vaatimus: salasanan HASH (BCrypt). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
