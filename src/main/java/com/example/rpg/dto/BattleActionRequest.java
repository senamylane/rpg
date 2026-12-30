package com.example.rpg.dto;

import com.example.rpg.enums.Spell;

import java.util.List;
import java.util.UUID;

public record BattleActionRequest(
        String battleId,
        Long saveHeroId,
        String actionType, // ATTACK, SPELL, TAKE_BREATH
        Spell spell,
        List<UUID> targetEnemyIds
) {
}