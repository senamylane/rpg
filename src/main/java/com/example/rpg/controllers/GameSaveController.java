package com.example.rpg.controllers;

import com.example.rpg.dto.CreateSaveRequest;
import com.example.rpg.dto.GameSaveDetailDto;
import com.example.rpg.dto.GameSaveSummaryDto;
import com.example.rpg.dto.SaveHeroDto;
import com.example.rpg.gameElements.GameSave;
import com.example.rpg.jpa.GameSaveRepository;
import com.example.rpg.services.GameSaveService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/saves")
public class GameSaveController {

    private final GameSaveService gameSaveService;
    private final GameSaveRepository gameSaveRepository;

    public GameSaveController(GameSaveService gameSaveService, GameSaveRepository gameSaveRepository) {
        this.gameSaveService = gameSaveService;
        this.gameSaveRepository = gameSaveRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameSaveDetailDto createSave(@RequestBody CreateSaveRequest request) {
        String slotName = (request.slotName() == null || request.slotName().isBlank())
                ? "Novo Save"
                : request.slotName().trim();

        GameSave saved = gameSaveService.createNewSave(slotName, request.templateIds());
        return toDetailDto(saved);
    }

    @GetMapping
    public List<GameSaveSummaryDto> listSaves() {
        return gameSaveRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(s -> new GameSaveSummaryDto(
                        s.getId(),
                        s.getSlotName(),
//                        s.getCurrentZone().name(),
                        s.getActiveBattleId(),
                        s.getParty().size(),
                        s.getUpdatedAt().toString()
                ))
                .toList();
    }

    @GetMapping("/{saveId}")
    public GameSaveDetailDto getSave(@PathVariable Long saveId) {
        GameSave save = gameSaveRepository.findWithPartyById(saveId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Save não encontrado"));
        return toDetailDto(save);
    }

    private GameSaveDetailDto toDetailDto(GameSave save) {
        List<SaveHeroDto> party = save.getParty().stream()
                .map(h -> new SaveHeroDto(
                        h.getId(),
                        h.getTemplate().getId(),
                        h.getName(),
                        h.getClassType().name(),
                        h.getLevel(),
                        h.getExperience(),
                        h.getHp(),
                        h.getMaxHp(),
                        h.getMana(),
                        h.getMaxMana(),
                        h.getAttack(),
                        h.getDefense(),
                        h.getCurrentZone().name()
                ))
                .toList();

        return new GameSaveDetailDto(
                save.getId(),
                save.getSlotName(),
//                save.getCurrentZone().name(),
                save.getActiveBattleId(),
                party
        );
    }
}