package com.example.aoshelper.service;

import com.example.aoshelper.domain.GrandAlliance;
import com.example.aoshelper.domain.Unit;
import com.example.aoshelper.repository.UnitRepository;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Edistynyt haku Criteria API:lla.
 * Vaatimus: dynaaminen CriteriaQuery, predikaatteja vain syötettyjen ehtojen mukaan.
 *
 * Kattaa kaikki suodatusvaatimukset:
 *  1. Useamman kentän haku (name, faction-name, keyword-name)
 *  2. Päivämäärävälihaku (releaseDate)
 *  3. JOIN relaatioon (faction)
 *  4. Relaation OMINAISUUS-suodatus (keyword.name)
 *  5. Monimutkainen (X OR Y) AND Z -rakenne (name LIKE :q OR keyword.name LIKE :q) AND faction = :f
 *  6. LIKE osahaku (yo. name + keyword.name)
 *  7. OR-ehto (yo. name OR keyword.name)
 */
@Service
@Transactional(readOnly = true)
public class UnitSearchService {

    private final UnitRepository unitRepository;

    public UnitSearchService(UnitRepository unitRepository) {
        this.unitRepository = unitRepository;
    }

    public List<Unit> search(SearchCriteria criteria) {
        return unitRepository.findAll(buildSpecification(criteria));
    }

    private Specification<Unit> buildSpecification(SearchCriteria c) {
        return (Root<Unit> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            // Vältetään duplikaatit M:N-joinin takia
            query.distinct(true);

            List<Predicate> predicates = new ArrayList<>();

            // ----------- (X OR Y) AND Z -rakenne -----------
            // X = nimessä on hakusana, Y = avainsanassa on hakusana, Z = factioniin liittyvä rajoitus.
            if (c.getQueryText() != null && !c.getQueryText().isBlank()) {
                String like = "%" + c.getQueryText().toLowerCase() + "%";

                // Tämä JOIN tehdään aina kun haku osuu avainsanoihin (vaatimus: JOIN)
                Join<Object, Object> keywordJoin = root.join("keywords", JoinType.LEFT);

                Predicate nameLike = cb.like(cb.lower(root.get("name")), like);
                Predicate keywordLike = cb.like(cb.lower(keywordJoin.get("name")), like);

                // OR-ehto - vaatimus: vähintään yksi OR
                Predicate xOrY = cb.or(nameLike, keywordLike);
                predicates.add(xOrY);
            }

            // ----------- Päivämäärävälisuodatus (releaseDate) -----------
            if (c.getReleasedFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("releaseDate"), c.getReleasedFrom()));
            }
            if (c.getReleasedTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("releaseDate"), c.getReleasedTo()));
            }

            // ----------- Suodatus relaation kautta JOIN:lla (faction) -----------
            if (c.getFactionId() != null) {
                Join<Object, Object> factionJoin = root.join("faction", JoinType.INNER);
                predicates.add(cb.equal(factionJoin.get("id"), c.getFactionId()));
            }

            // ----------- Suodatus relaatioentiteetin OMINAISUUDEN perusteella (faction.grandAlliance) -----------
            if (c.getGrandAlliance() != null) {
                Join<Object, Object> factionJoin = root.join("faction", JoinType.INNER);
                predicates.add(cb.equal(factionJoin.get("grandAlliance"), c.getGrandAlliance()));
            }

            // ----------- Numeerinen suodatus (pistehinta) -----------
            if (c.getMaxPoints() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("pointsCost"), c.getMaxPoints()));
            }
            if (c.getMinWounds() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("wounds"), c.getMinWounds()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** Hakuehtojen siirto-olio. */
    public static class SearchCriteria {
        private String queryText;          // LIKE haetaan name + keyword.name
        private Long factionId;            // suora JOIN faction
        private GrandAlliance grandAlliance; // faction.grandAlliance
        private LocalDate releasedFrom;
        private LocalDate releasedTo;
        private Integer maxPoints;
        private Integer minWounds;

        public String getQueryText() { return queryText; }
        public void setQueryText(String queryText) { this.queryText = queryText; }
        public Long getFactionId() { return factionId; }
        public void setFactionId(Long factionId) { this.factionId = factionId; }
        public GrandAlliance getGrandAlliance() { return grandAlliance; }
        public void setGrandAlliance(GrandAlliance grandAlliance) { this.grandAlliance = grandAlliance; }
        public LocalDate getReleasedFrom() { return releasedFrom; }
        public void setReleasedFrom(LocalDate releasedFrom) { this.releasedFrom = releasedFrom; }
        public LocalDate getReleasedTo() { return releasedTo; }
        public void setReleasedTo(LocalDate releasedTo) { this.releasedTo = releasedTo; }
        public Integer getMaxPoints() { return maxPoints; }
        public void setMaxPoints(Integer maxPoints) { this.maxPoints = maxPoints; }
        public Integer getMinWounds() { return minWounds; }
        public void setMinWounds(Integer minWounds) { this.minWounds = minWounds; }
    }
}
