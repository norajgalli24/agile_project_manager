package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.Epic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EpicRepository extends JpaRepository<Epic, Long> {

    // Liste des Epics d'un ProductBacklog
    List<Epic> findByProductBacklogId(Long productBacklogId);

    // Retrouve l'Epic par défaut d'un ProductBacklog (règle R1)
    Optional<Epic> findByProductBacklogIdAndParDefautTrue(Long productBacklogId);
}
