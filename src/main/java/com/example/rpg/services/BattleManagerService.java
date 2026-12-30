package com.example.rpg.services;

import com.example.rpg.dto.CharacterSpellRequest;
import com.example.rpg.enums.BattleStatus;
import com.example.rpg.enums.Spell;
import com.example.rpg.enums.Zone;
import com.example.rpg.gameCharacter.Enemy;
import com.example.rpg.gameCharacter.GameCharacter;
import com.example.rpg.gameCharacter.Hero;
import com.example.rpg.gameElements.Battle;
import com.example.rpg.gameElements.SaveHero;
import com.example.rpg.jpa.BattleRepository;
import com.example.rpg.jpa.CharacterRepository;
import com.example.rpg.jpa.EnemyRepository;
import com.example.rpg.jpa.SaveHeroRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BattleManagerService {

    private static final int HARD_CAP_ENEMIES = 6;

    private final CharacterRepository characterRepository;
    private final EnemyRepository enemyRepository;
    private final BattleRepository battleRepository;
    private final CharacterService characterService;
    private final SaveHeroRepository saveHeroRepository;

    public BattleManagerService(
            CharacterRepository characterRepository,
            EnemyRepository enemyRepository,
            BattleRepository battleRepository,
            CharacterService characterService,
            SaveHeroRepository saveHeroRepository) {
        this.characterRepository = characterRepository;
        this.enemyRepository = enemyRepository;
        this.battleRepository = battleRepository;
        this.characterService = characterService;
        this.saveHeroRepository = saveHeroRepository;
    }

    @Transactional
    public Battle initBattle(List<Long> heroIds) {
        if (heroIds == null || heroIds.size() < Battle.MIN_PLAYERS || heroIds.size() > Battle.MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Battle requires between " + Battle.MIN_PLAYERS + " and " + Battle.MAX_PLAYERS + " heroes"
            );
        }

        Set<Long> uniqueHeroIds = new LinkedHashSet<>(heroIds);
        if (uniqueHeroIds.size() != heroIds.size()) {
            throw new IllegalArgumentException("Duplicate heroes are not allowed in the same battle");
        }

        for (Long heroId : uniqueHeroIds) {
            if (battleRepository.existsByPlayers_IdAndStatus(heroId, BattleStatus.IN_PROGRESS)) {
                throw new IllegalStateException("Hero already in an active battle: ID " + heroId);
            }
        }

        List<SaveHero> party = new ArrayList<>(uniqueHeroIds.size());
        for (Long heroId : uniqueHeroIds) {
            SaveHero hero = saveHeroRepository.findById(heroId)
                    .orElseThrow(() -> new IllegalArgumentException("Character not found with ID: " + heroId));
            party.add(hero);
        }

        SaveHero leadHero = party.get(0);
        Zone currentZone = leadHero.getCurrentZone();
        List<Enemy> possibleEnemies = enemyRepository.findBySpawnZone(currentZone);

        if (possibleEnemies.isEmpty()) {
            throw new IllegalStateException("No enemies configured for zone: " + currentZone);
        }

        int minEnemies = calculateMinEnemies(party);
        int maxEnemies = calculateMaxEnemies(party, minEnemies);
        int numEnemies = (minEnemies == maxEnemies)
                ? minEnemies
                : ThreadLocalRandom.current().nextInt(minEnemies, maxEnemies + 1);

        List<Enemy> spawnedEnemies = new ArrayList<>(numEnemies);
        for (int i = 0; i < numEnemies; i++) {
            int randomIndex = ThreadLocalRandom.current().nextInt(possibleEnemies.size());
            Enemy enemyTemplate = possibleEnemies.get(randomIndex);
            spawnedEnemies.add(enemyTemplate.copy(UUID.randomUUID()));
        }

        Battle battle = new Battle(party, spawnedEnemies);
        return battleRepository.save(battle);
    }

    // Backward-compatible single-hero overload
    @Transactional
    public Battle initBattle(Long characterId) {
        return battleRepository.findByPlayers_IdAndStatus(characterId, BattleStatus.IN_PROGRESS)
                .orElseGet(() -> initBattle(List.of(characterId)));
    }

    private int calculateMinEnemies(List<SaveHero> party) {
        int maxLevel = party.stream().mapToInt(SaveHero::getLevel).max().orElse(1);
        int level = Math.max(1, maxLevel);
        return Math.min(HARD_CAP_ENEMIES, ((level - 1) / 10) + 1);
    }

    private int calculateMaxEnemies(List<SaveHero> party, int minEnemies) {
        int maxLevel = party.stream().mapToInt(SaveHero::getLevel).max().orElse(1);
        int level = Math.max(1, maxLevel);
        int maxLimit = ((level - 1) / 10) + 2;
        return Math.min(HARD_CAP_ENEMIES, Math.max(minEnemies, maxLimit));
    }

    @Transactional
    public Battle endBattle(UUID battleId) {
        Battle battle = battleRepository.findById(battleId)
                .orElseThrow(() -> new IllegalArgumentException("Battle not found with ID: " + battleId));

        if (battle.isFinished()) {
            return battle;
        }

        int totalExpGained = battle.getEnemies().stream()
                .filter(enemy -> enemy.getHp() <= 0)
                .mapToInt(Enemy::getExpGiven)
                .sum();

        for (SaveHero hero : battle.getSaveHeroes()) {
            characterService.addExperienceAndProcessLevelUp(hero, totalExpGained);
            saveHeroRepository.save(hero);
        }

        boolean allEnemiesDefeated = battle.getEnemies().stream()
                .allMatch(enemy -> enemy.getHp() <= 0);

        battle.setStatus(allEnemiesDefeated ? BattleStatus.VICTORY : BattleStatus.DEFEAT);
        battle.clearEnemies();

        return battleRepository.save(battle);
    }

    public void attack(GameCharacter attacker, GameCharacter target) {
        attacker.attack(target);
    }

    public void useSpell(GameCharacter attacker, List<GameCharacter> targets, Spell spell)
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        attacker.useSpell(spell, targets);
    }

    @Transactional
    public Enemy getEnemyById(UUID battleId, UUID enemyId) {
        Battle battle = battleRepository.findById(battleId)
                .orElseThrow(() -> new IllegalArgumentException("Battle not found with ID: " + battleId));

        if (battle.isFinished()) {
            throw new IllegalStateException("Cannot query enemies from a finished battle.");
        }

        return battle.getEnemies().stream()
                .filter(enemy -> enemy.getEnemy_id().equals(enemyId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No enemy found with ID " + enemyId + " in battle " + battleId
                ));
    }

    public Battle getActiveBattle(Long characterId) {
        return battleRepository.findByPlayers_IdAndStatus(characterId, BattleStatus.IN_PROGRESS)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No active battle found for character ID: " + characterId
                ));
    }

    @Transactional
    public List<GameCharacter> processSpell(CharacterSpellRequest request)
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Battle battle = battleRepository.findById(request.getBattle_id())
                .orElseThrow(() -> new IllegalArgumentException("Battle not found"));

        if (battle.isFinished()) {
            throw new IllegalStateException("Battle is already finished");
        }

        SaveHero caster = battle.getSaveHeroes().stream()
                .filter(h -> h.getId().equals(request.getCharacter_id()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Player is not part of this battle"));

        if (caster.getHp() <= 0) {
            throw new IllegalStateException("Defeated hero cannot cast spells");
        }

        Spell spell = resolveSpell(request.getSpell());

        if (caster.getClassType() != spell.getClassType()) {
            throw new IllegalStateException(
                    caster.getName() + " cannot cast spells of class " + spell.getClassType()
            );
        }

        if (caster.getMana() < spell.getManaCost()) {
            throw new IllegalStateException("Not enough mana");
        }

        List<UUID> requestedTargets = request.getTargets();
        if (requestedTargets == null || requestedTargets.isEmpty()) {
            throw new IllegalArgumentException("At least one target is required");
        }

        Set<UUID> uniqueTargets = new LinkedHashSet<>(requestedTargets);
        List<GameCharacter> targets = new ArrayList<>();
        int remainingTargets = spell.getNumTargets();

        for (UUID uuid : uniqueTargets) {
            if (remainingTargets <= 0) {
                break;
            }
            Enemy targetEnemy = battle.getEnemies().stream()
                    .filter(e -> e.getEnemy_id().equals(uuid))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Enemy not found: " + uuid));

            if (targetEnemy.getHp() > 0) {
                targets.add(targetEnemy);
                remainingTargets--;
            }
        }

        if (targets.isEmpty()) {
            throw new IllegalStateException("No valid living targets selected");
        }

        Hero casterCombat = toCombatHero(caster);
        casterCombat.setMana(caster.getMana() - spell.getManaCost());
        casterCombat.useSpell(spell, targets);

        syncFromCombatHero(caster, casterCombat);
        saveHeroRepository.save(caster);
        battleRepository.save(battle);

        return targets;
    }

    private Spell resolveSpell(String rawSpell) {
        if (rawSpell == null || rawSpell.isBlank()) {
            throw new IllegalArgumentException("Spell cannot be null or blank");
        }
        try {
            return Spell.valueOf(rawSpell);
        } catch (IllegalArgumentException ex) {
            for (Spell s : Spell.values()) {
                if (s.name().equalsIgnoreCase(rawSpell.trim())) {
                    return s;
                }
            }
            throw new IllegalArgumentException("Invalid spell: " + rawSpell);
        }
    }

    private Hero toCombatHero(SaveHero saveHero) {
        Hero combatHero = Hero.getClass(saveHero.getClassType(), saveHero.getName());
        combatHero.setId(saveHero.getId());
        syncFromCombatHero(saveHero, combatHero);
        return combatHero;
    }

    private void syncFromCombatHero(SaveHero saveHero, Hero combatHero) {
        saveHero.setLevel(combatHero.getLevel());
        saveHero.setExperience(combatHero.getExperience());
        saveHero.setNextLevelExperience(combatHero.getNextLevelExperience());
        saveHero.setMaxHp(combatHero.getMaxHp());
        saveHero.setHp(combatHero.getHp());
        saveHero.setMaxMana(combatHero.getMaxMana());
        saveHero.setMana(combatHero.getMana());
        saveHero.setAttack(combatHero.getAttack());
        saveHero.setDefense(combatHero.getDefense());
        saveHero.setMagic(combatHero.getMagic());
        saveHero.setResistance(combatHero.getResistance());
        saveHero.setDexterity(combatHero.getDexterity());
        saveHero.setCurrentZone(combatHero.getCurrentZone());
    }
}