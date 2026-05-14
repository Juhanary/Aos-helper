package com.example.aoshelper.service;

import com.example.aoshelper.domain.Keyword;
import com.example.aoshelper.repository.KeywordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class KeywordService {

    private final KeywordRepository keywordRepository;

    public KeywordService(KeywordRepository keywordRepository) {
        this.keywordRepository = keywordRepository;
    }

    public List<Keyword> findAll() { return keywordRepository.findAll(); }
    public Optional<Keyword> findById(Long id) { return keywordRepository.findById(id); }
    public Keyword save(Keyword keyword) { return keywordRepository.save(keyword); }
    public void delete(Keyword keyword) { keywordRepository.delete(keyword); }
}
