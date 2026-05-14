package com.example.aoshelper.config;

import com.example.aoshelper.domain.*;
import com.example.aoshelper.repository.*;
import com.example.aoshelper.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Siemendata: käyttäjät, fraktiot, yksiköt, avainsanat, taktiikkakortit. */
@Configuration
public class DataLoader {

    @org.springframework.context.annotation.Bean
    CommandLineRunner seed(UserService userService,
                           FactionRepository factions,
                           KeywordRepository keywords,
                           UnitRepository units,
                           BattleTacticRepository tactics) {
        return args -> {
            seedUsers(userService);
            seedTactics(tactics);
            if (factions.count() == 0) {
                seedAosData(factions, keywords, units);
            }
        };
    }

    private void seedUsers(UserService userService) {
        if (!userService.usernameExists("admin")) {
            userService.createUser("admin", "admin123", "admin@example.com",
                    "Administrator", Role.ADMIN, "Stormcast Eternals");
        }
        if (!userService.usernameExists("super")) {
            userService.createUser("super", "super123", "super@example.com",
                    "Super User", Role.SUPER, "Skaven");
        }
        if (!userService.usernameExists("user")) {
            userService.createUser("user", "user123", "user@example.com",
                    "Demo User", Role.USER, "Idoneth Deepkin");
        }
    }

    private void seedTactics(BattleTacticRepository repo) {
        repo.deleteAll();

        // Card 1: Master the Paths
        repo.save(new BattleTactic("Master the Paths", 1, BattleTacticTier.AFFRAY,
                "Destroy an enemy HERO unit this turn.", "🗡️"));
        repo.save(new BattleTactic("Master the Paths", 1, BattleTacticTier.STRIKE,
                "Have more friendly units in neutral territory than your opponent at the end of this turn.", "🗺️"));
        repo.save(new BattleTactic("Master the Paths", 1, BattleTacticTier.DOMINATION,
                "Have friendly units in three different battlefield quarters at the end of this turn, with no more than one in your own territory.", "👑"));

        // Card 2: Restless Energy
        repo.save(new BattleTactic("Restless Energy", 2, BattleTacticTier.AFFRAY,
                "Control an objective at the end of this turn that your opponent controlled at the end of the previous turn.", "⚡"));
        repo.save(new BattleTactic("Restless Energy", 2, BattleTacticTier.STRIKE,
                "Control all objectives in your opponent's territory at the end of this turn.", "⚔️"));
        repo.save(new BattleTactic("Restless Energy", 2, BattleTacticTier.DOMINATION,
                "Control every objective on the battlefield at the end of this turn.", "🏆"));

        // Card 3: Intercept and Recover
        repo.save(new BattleTactic("Intercept and Recover", 3, BattleTacticTier.AFFRAY,
                "Destroy 1 enemy unit carrying a Ghyranite Treasure.", "💎"));
        repo.save(new BattleTactic("Intercept and Recover", 3, BattleTacticTier.STRIKE,
                "Destroy 2 enemy units carrying a Ghyranite Treasure.", "💎💎"));
        repo.save(new BattleTactic("Intercept and Recover", 3, BattleTacticTier.DOMINATION,
                "Destroy 3 enemy units carrying a Ghyranite Treasure.", "💎💎💎"));

        // Card 4: Wrathful Cycles
        repo.save(new BattleTactic("Wrathful Cycles", 4, BattleTacticTier.AFFRAY,
                "Control more objectives than your opponent at the end of this turn.", "🔥"));
        repo.save(new BattleTactic("Wrathful Cycles", 4, BattleTacticTier.STRIKE,
                "You are the underdog and at least half of your units used a FIGHT ability this turn.", "⚔️🔥"));
        repo.save(new BattleTactic("Wrathful Cycles", 4, BattleTacticTier.DOMINATION,
                "Have a unit in each battlefield quarter, control more objectives than your opponent, and have no enemy units contesting your objectives.", "🌋"));

        // Card 5: Scouting Force
        repo.save(new BattleTactic("Scouting Force", 5, BattleTacticTier.AFFRAY,
                "Have 3 or more friendly SCOUT units wholly outside your territory at the end of this turn.", "🔭"));
        repo.save(new BattleTactic("Scouting Force", 5, BattleTacticTier.STRIKE,
                "Have SCOUT units contesting 3 or more objectives or terrain features in your opponent's territory at the end of this turn.", "🗺️🔭"));
        repo.save(new BattleTactic("Scouting Force", 5, BattleTacticTier.DOMINATION,
                "Have a SCOUT unit contesting a controlled non-faction terrain feature in your opponent's territory, more than 6\" from your territory.", "🏔️🔭"));

        // Card 6: Attuned to Ghyran
        repo.save(new BattleTactic("Attuned to Ghyran", 6, BattleTacticTier.AFFRAY,
                "Have 2 or more friendly units within 3\" of the battlefield centre and not in combat at the end of this turn.", "🌿"));
        repo.save(new BattleTactic("Attuned to Ghyran", 6, BattleTacticTier.STRIKE,
                "Have 2 or more units retreat this turn AND 2 or more other units charge the enemies those units retreated from.", "🌿⚡"));
        repo.save(new BattleTactic("Attuned to Ghyran", 6, BattleTacticTier.DOMINATION,
                "Have no enemy units in your territory or neutral territory at the end of this turn.", "🌳"));
    }

    private void seedAosData(FactionRepository factions, KeywordRepository keywords,
                             UnitRepository units) {
        // Avainsanat
        Keyword infantry = keywords.save(new Keyword("INFANTRY", KeywordCategory.UNIT_TYPE,
                LocalDate.of(2015, 1, 1), true));
        Keyword cavalry = keywords.save(new Keyword("CAVALRY", KeywordCategory.UNIT_TYPE,
                LocalDate.of(2015, 1, 1), true));
        Keyword hero = keywords.save(new Keyword("HERO", KeywordCategory.ROLE,
                LocalDate.of(2015, 1, 1), true));
        Keyword wizard = keywords.save(new Keyword("WIZARD", KeywordCategory.MAGIC,
                LocalDate.of(2015, 1, 1), true));
        Keyword monster = keywords.save(new Keyword("MONSTER", KeywordCategory.UNIT_TYPE,
                LocalDate.of(2015, 1, 1), true));
        Keyword totem = keywords.save(new Keyword("TOTEM", KeywordCategory.OTHER,
                LocalDate.of(2017, 6, 1), false));

        // Faction 1: Stormcast Eternals
        Faction stormcast = factions.save(new Faction("Stormcast Eternals", GrandAlliance.ORDER,
                "Scions of the Storm", LocalDate.of(2015, 7, 4)));
        stormcast.setDescription("Sigmarin pyhät soturit, jotka iskevät salaman saattamana.");
        factions.save(stormcast);

        Unit liberators = new Unit("Liberators", 100, 5, 2, 4,
                LocalDate.of(2015, 7, 4), stormcast);
        liberators.setKeywords(new HashSet<>(Set.of(infantry)));
        units.save(liberators);

        Unit prosecutors = new Unit("Prosecutors", 130, 12, 2, 4,
                LocalDate.of(2015, 7, 4), stormcast);
        prosecutors.setKeywords(new HashSet<>(Set.of(infantry)));
        units.save(prosecutors);

        Unit lordCelestant = new Unit("Lord-Celestant", 175, 5, 6, 3,
                LocalDate.of(2015, 7, 4), stormcast);
        lordCelestant.setKeywords(new HashSet<>(Set.of(hero, infantry)));
        units.save(lordCelestant);

        // Faction 2: Skaven
        Faction skaven = factions.save(new Faction("Skaven", GrandAlliance.CHAOS,
                "Scurry Away!", LocalDate.of(2019, 9, 28)));
        skaven.setDescription("Salavihkainen rotturotu, jolla on hullu määrä keinoja.");
        factions.save(skaven);

        Unit clanrats = new Unit("Clanrats", 110, 6, 1, 6,
                LocalDate.of(2019, 9, 28), skaven);
        clanrats.setKeywords(new HashSet<>(Set.of(infantry)));
        units.save(clanrats);

        Unit stormvermin = new Unit("Stormvermin", 130, 6, 1, 5,
                LocalDate.of(2019, 9, 28), skaven);
        stormvermin.setKeywords(new HashSet<>(Set.of(infantry)));
        units.save(stormvermin);

        Unit greySeer = new Unit("Grey Seer", 140, 6, 4, 5,
                LocalDate.of(2019, 9, 28), skaven);
        greySeer.setKeywords(new HashSet<>(Set.of(hero, wizard)));
        units.save(greySeer);

        // Faction 3: Idoneth Deepkin
        Faction idoneth = factions.save(new Faction("Idoneth Deepkin", GrandAlliance.ORDER,
                "Tides of Death", LocalDate.of(2018, 4, 14)));
        idoneth.setDescription("Synkät syvyyksien örjyt jotka ratsastavat alfasusilla.");
        factions.save(idoneth);

        Unit namarti = new Unit("Namarti Thralls", 110, 6, 1, 5,
                LocalDate.of(2018, 4, 14), idoneth);
        namarti.setKeywords(new HashSet<>(Set.of(infantry)));
        units.save(namarti);

        Unit eidolon = new Unit("Eidolon of Mathlann", 380, 12, 13, 3,
                LocalDate.of(2018, 4, 14), idoneth);
        eidolon.setKeywords(new HashSet<>(Set.of(hero, monster, wizard, totem)));
        units.save(eidolon);

        // Faction 4: Sons of Behemat
        Faction sons = factions.save(new Faction("Sons of Behemat", GrandAlliance.DESTRUCTION,
                "Big Stomp", LocalDate.of(2020, 8, 22)));
        sons.setDescription("Jättikokoisia mega-gargantteja jotka tallaavat kaiken polustaan.");
        factions.save(sons);

        Unit megaboss = new Unit("Mega-Gargant", 480, 8, 35, 4,
                LocalDate.of(2020, 8, 22), sons);
        megaboss.setKeywords(new HashSet<>(Set.of(monster, hero)));
        units.save(megaboss);
    }
}
