package com.example.rpg.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class InitBattleRequest {

    @JsonProperty("character_ids")
    @NotEmpty(message = "At least 1 hero is required")
    @Size(min = 1, max = 4, message = "Battle supports 1 to 4 heroes")
    private List<Long> characterIds;

    public List<Long> getCharacterIds() {
        return characterIds;
    }

    public void setCharacterIds(List<Long> characterIds) {
        this.characterIds = characterIds;
    }
}