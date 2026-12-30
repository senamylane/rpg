package com.example.rpg.dto;

import java.util.List;

public record CreateSaveRequest(
        String slotName,
        List<Long> templateIds
) {
}
