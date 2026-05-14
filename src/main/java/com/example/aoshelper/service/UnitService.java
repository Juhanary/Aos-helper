package com.example.aoshelper.service;

import com.example.aoshelper.domain.Unit;
import com.example.aoshelper.domain.UnitHistory;
import com.example.aoshelper.repository.UnitHistoryRepository;
import com.example.aoshelper.repository.UnitRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UnitService {

    private final UnitRepository unitRepository;
    private final UnitHistoryRepository unitHistoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UnitService(UnitRepository unitRepository,
                       UnitHistoryRepository unitHistoryRepository,
                       ApplicationEventPublisher eventPublisher) {
        this.unitRepository = unitRepository;
        this.unitHistoryRepository = unitHistoryRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<Unit> findAll() { return unitRepository.findAll(); }

    public Optional<Unit> findById(Long id) { return unitRepository.findById(id); }

    /** Tallennus + historiarivin kirjaus. Vaatimus: historiatieto jokaisesta muutoksesta. */
    public Unit save(Unit unit) {
        boolean isNew = (unit.getId() == null);
        Unit saved = unitRepository.save(unit);
        recordHistory(saved, isNew ? UnitHistory.ChangeType.CREATE : UnitHistory.ChangeType.UPDATE,
                isNew ? "Yksikkö lisätty" : "Yksikköä muokattu");
        eventPublisher.publishEvent(new UnitChangedEvent(saved.getId()));
        return saved;
    }

    public void delete(Unit unit) {
        recordHistory(unit, UnitHistory.ChangeType.DELETE, "Yksikkö poistettu");
        unitRepository.delete(unit);
        eventPublisher.publishEvent(new UnitChangedEvent(unit.getId()));
    }

    private void recordHistory(Unit unit, UnitHistory.ChangeType changeType, String summary) {
        UnitHistory h = new UnitHistory();
        h.setUnitId(unit.getId());
        h.setUnitName(unit.getName());
        h.setFactionName(unit.getFaction() != null ? unit.getFaction().getName() : "-");
        h.setPointsCost(unit.getPointsCost());
        h.setWounds(unit.getWounds());
        h.setMove(unit.getMove());
        h.setSave(unit.getSave());
        h.setChangeType(changeType);
        h.setChangedAt(LocalDateTime.now());
        var auth = SecurityContextHolder.getContext().getAuthentication();
        h.setChangedBy(auth != null ? auth.getName() : "system");
        h.setSummary(summary);
        unitHistoryRepository.save(h);
    }

    /** Server Push -tapahtuma. Vaatimus: Server Push. */
    public record UnitChangedEvent(Long unitId) { }
}
