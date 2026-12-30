package com.example.rpg.jpa;

import com.example.rpg.enums.ClassType;
import com.example.rpg.gameCharacter.HeroTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HeroTemplateRepository extends JpaRepository<HeroTemplate, Long> {

    Optional<HeroTemplate> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<HeroTemplate> findByClassType(ClassType classType);

    List<HeroTemplate> findAllByOrderByIdAsc();
}