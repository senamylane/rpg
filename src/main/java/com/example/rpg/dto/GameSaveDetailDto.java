package com.example.rpg.dto;

import java.util.List;

public record GameSaveDetailDto(
        Long id,
        String slotName,
//        String currentZone,
        String activeBattleId,
        List<SaveHeroDto> party
) {
}
