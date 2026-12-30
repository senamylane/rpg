package com.example.rpg.jpa;

import com.example.rpg.gameElements.GameSave;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameSaveRepository extends JpaRepository<GameSave, Long> {

    List<GameSave> findAllByOrderByUpdatedAtDesc();

    @EntityGraph(attributePaths = "party")
    Optional<GameSave> findWithPartyById(Long id);
}