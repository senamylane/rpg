package com.example.rpg.dto;

public record SaveHeroDto(
        Long saveHeroId,
        Long templateId,
        String name,
        String classType,
        int level,
        int experience,
        int hp,
        int maxHp,
        int mana,
        int maxMana,
        int attack,
        int defense,
        String currentZone
) {
}

