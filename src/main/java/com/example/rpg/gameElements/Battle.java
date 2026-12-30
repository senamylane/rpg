package com.example.rpg.gameElements;

import com.example.rpg.enums.BattleStatus;
import com.example.rpg.enums.Turn;
import com.example.rpg.gameCharacter.Enemy;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "active_battles")
public class Battle {

    public static final int MIN_PLAYERS = 1;
    public static final int MAX_PLAYERS = 4;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "battle_save_heroes",
            joinColumns = @JoinColumn(name = "battle_id"),
            inverseJoinColumns = @JoinColumn(name = "save_hero_id")
    )
    private List<SaveHero> saveHeroes = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "battle_id")
    private List<Enemy> enemies = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private BattleStatus status = BattleStatus.IN_PROGRESS;

    @Enumerated(EnumType.STRING)
    private Turn currentTurn = Turn.PLAYER;

    private int turnCount = 1;

    public Battle() {
    }

    public Battle(SaveHero player, List<Enemy> enemies) {
        if (player != null) {
            this.saveHeroes.add(player);
        }
        if (enemies != null) {
            this.enemies = enemies;
        }
    }

    public Battle(List<SaveHero> saveHeroes, List<Enemy> enemies) {
        setPlayers(saveHeroes);
        if (enemies != null) {
            this.enemies = enemies;
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public List<SaveHero> getSaveHeroes() {
        return saveHeroes;
    }

    public void setPlayers(List<SaveHero> saveHeroes) {
        if (saveHeroes == null || saveHeroes.size() < MIN_PLAYERS || saveHeroes.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Battle requires between " + MIN_PLAYERS + " and " + MAX_PLAYERS + " saveHeroes"
            );
        }
        this.saveHeroes = new ArrayList<>(saveHeroes);
    }

    /**
     * Backward-compatible helper for single-hero callers; returns first hero or null.
     */
    public SaveHero getPlayer() {
        return saveHeroes.isEmpty() ? null : saveHeroes.get(0);
    }

    /**
     * Backward-compatible helper for single-hero callers.
     */
    public void setPlayer(SaveHero player) {
        this.saveHeroes.clear();
        if (player != null) {
            this.saveHeroes.add(player);
        }
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public void setEnemies(List<Enemy> enemies) {
        this.enemies = enemies;
    }

    public BattleStatus getStatus() {
        return status;
    }

    public void setStatus(BattleStatus status) {
        this.status = status;
    }

    public Turn getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(Turn currentTurn) {
        this.currentTurn = currentTurn;
    }

    public int getTurnCount() {
        return turnCount;
    }

    public void setTurnCount(int turnCount) {
        this.turnCount = turnCount;
    }

    public boolean isFinished() {
        return status != BattleStatus.IN_PROGRESS;
    }

    public void clearEnemies() {
        this.enemies.clear();
    }

}