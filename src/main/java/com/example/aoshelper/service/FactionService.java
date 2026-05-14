package com.example.aoshelper.service;

import com.example.aoshelper.domain.Faction;
import com.example.aoshelper.repository.FactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FactionService {

    private final FactionRepository factionRepository;

    public FactionService(FactionRepository factionRepository) {
        this.factionRepository = factionRepository;
    }

    public List<Faction> findAll() { return factionRepository.findAll(); }
    public Optional<Faction> findById(Long id) { return factionRepository.findById(id); }
    public Faction save(Faction faction) { return factionRepository.save(faction); }
    public void delete(Faction faction) { factionRepository.delete(faction); }
}
