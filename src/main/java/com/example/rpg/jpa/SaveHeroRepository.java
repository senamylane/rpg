package com.example.rpg.jpa;

import com.example.rpg.gameElements.SaveHero;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SaveHeroRepository extends JpaRepository<SaveHero, Long> {

    List<SaveHero> findByGameSaveId(Long gameSaveId);

    Optional<SaveHero> findByIdAndGameSaveId(Long id, Long gameSaveId);

    List<SaveHero> findByTemplateId(Long templateId);
}