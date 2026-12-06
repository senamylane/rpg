package com.example.rpg.gameElements;

import com.example.rpg.enums.BattleStatus;
import com.example.rpg.enums.Turn;
import com.example.rpg.gameCharacter.Enemy;
import com.example.rpg.gameCharacter.Hero;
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
            name = "battle_heroes",
            joinColumns = @JoinColumn(name = "battle_id"),
            inverseJoinColumns = @JoinColumn(name = "character_id")
    )
    private List<Hero> players = new ArrayList<>();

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

    public Battle(Hero player, List<Enemy> enemies) {
        if (player != null) {
            this.players.add(player);
        }
        if (enemies != null) {
            this.enemies = enemies;
        }
    }

    public Battle(List<Hero> players, List<Enemy> enemies) {
        setPlayers(players);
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

    public List<Hero> getPlayers() {
        return players;
    }

    public void setPlayers(List<Hero> players) {
        if (players == null || players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Battle requires between " + MIN_PLAYERS + " and " + MAX_PLAYERS + " players"
            );
        }
        this.players = new ArrayList<>(players);
    }

    /**
     * Backward-compatible helper for single-hero callers; returns first hero or null.
     */
    public Hero getPlayer() {
        return players.isEmpty() ? null : players.get(0);
    }

    /**
     * Backward-compatible helper for single-hero callers.
     */
    public void setPlayer(Hero player) {
        this.players.clear();
        if (player != null) {
            this.players.add(player);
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