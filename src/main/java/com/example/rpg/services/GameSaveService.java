package com.example.rpg.services;

import com.example.rpg.gameCharacter.HeroTemplate;
import com.example.rpg.gameElements.GameSave;
import com.example.rpg.gameElements.SaveHero;
import com.example.rpg.jpa.GameSaveRepository;
import com.example.rpg.jpa.HeroTemplateRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
public class GameSaveService {

    private final GameSaveRepository saveRepository;
    private final HeroTemplateRepository templateRepository;

    public GameSaveService(GameSaveRepository saveRepository, HeroTemplateRepository templateRepository) {
        this.saveRepository = saveRepository;
        this.templateRepository = templateRepository;
    }

    @Transactional
    public GameSave createNewSave(String slotName, List<Long> templateIds) {
        if (templateIds == null || templateIds.isEmpty() || templateIds.size() > 4) {
            throw new IllegalArgumentException("A party deve ter entre 1 e 4 heróis.");
        }

        GameSave save = new GameSave();
        save.setSlotName(slotName);

        List<HeroTemplate> templates = templateRepository.findAllById(templateIds);
        if (templates.size() != new HashSet<>(templateIds).size()) {
            throw new IllegalArgumentException("Um ou mais HeroTemplate não foram encontrados.");
        }

        for (HeroTemplate template : templates) {
            save.getParty().add(SaveHero.fromTemplateLevel1(save, template));
        }

        return saveRepository.save(save);
    }
}