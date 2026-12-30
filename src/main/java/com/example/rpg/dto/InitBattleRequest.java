package com.example.rpg.dto;

import com.example.rpg.enums.Zone;

import java.util.List;

public record InitBattleRequest(
        Long saveId,
        List<Long> saveHeroIds,
        Zone zone
) {
}