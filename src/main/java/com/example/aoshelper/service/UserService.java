package com.example.aoshelper.service;

import com.example.aoshelper.domain.Role;
import com.example.aoshelper.domain.User;
import com.example.aoshelper.domain.UserProfile;
import com.example.aoshelper.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Rekisteröi uusi käyttäjä. Salasana hashataan BCryptillä ennen tallennusta.
     * Vaatimus: rekisteröitymissivu + salasana hashina.
     */
    public User register(String username, String rawPassword, String email,
                         String displayName, String favoriteFaction) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Käyttäjätunnus on jo käytössä");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Sähköposti on jo käytössä");
        }
        User user = new User(username, passwordEncoder.encode(rawPassword), email, displayName, Role.USER);
        UserProfile profile = new UserProfile();
        profile.setFavoriteFaction(favoriteFaction);
        profile.setExperienceYears(0);
        profile.setUser(user);
        user.setProfile(profile);
        return userRepository.save(user);
    }

    /** Käytetään seedauksessa & ylläpitäjän käyttäjänluonnissa. */
    public User createUser(String username, String rawPassword, String email,
                           String displayName, Role role, String favoriteFaction) {
        User user = new User(username, passwordEncoder.encode(rawPassword), email, displayName, role);
        UserProfile profile = new UserProfile();
        profile.setFavoriteFaction(favoriteFaction);
        profile.setExperienceYears(1);
        profile.setUser(user);
        user.setProfile(profile);
        return userRepository.save(user);
    }

    public User save(User user) {
        return userRepository.save(user);
    }
}
