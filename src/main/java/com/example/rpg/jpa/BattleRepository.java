package com.example.rpg.jpa;

import com.example.rpg.enums.BattleStatus;
import com.example.rpg.gameElements.Battle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BattleRepository extends JpaRepository<Battle, UUID> {

    // Finds the current active battle containing a given hero ID
    Optional<Battle> findByPlayers_IdAndStatus(Long heroId, BattleStatus status);

    // Checks if a hero is already engaged in combat with the given status
    boolean existsByPlayers_IdAndStatus(Long heroId, BattleStatus status);

    // Retrieves all battles associated with a hero ID
    List<Battle> findByPlayers_Id(Long heroId);
}