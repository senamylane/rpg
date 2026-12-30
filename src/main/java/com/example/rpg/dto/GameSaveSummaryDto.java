package com.example.rpg.dto;

public record GameSaveSummaryDto(
        Long id,
        String slotName,
        String currentZone,
//        String activeBattleId,
        int partySize,
        String updatedAt
) {
}
