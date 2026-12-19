package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.UserStory;
import com.projet_agile.agile_project_manager.model.enums.Priorite;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStoryRepository extends JpaRepository<UserStory, Long> {

    List<UserStory> findByEpicId(Long epicId);

    // Passe par Epic pour retrouver toutes les stories d'un ProductBacklog (sans
    // lien direct)
    List<UserStory> findByEpicProductBacklogId(Long productBacklogId);

    List<UserStory> findBySprintBacklogId(Long sprintBacklogId);

    List<UserStory> findByStatut(Statut statut);

    List<UserStory> findByPriorite(Priorite priorite);
    // AJOUT : même chose, mais triée par rang (ordre de priorité du backlog)
    // Toutes les stories d'un backlog, dans l'ordre de priorité.
    // Chemin : UserStory -> epic -> productBacklog -> id
    List<UserStory> findByEpicProductBacklogIdOrderByRangAsc(Long productBacklogId);
    // Nombre de stories d'un backlog
    // AJOUT : nombre de stories d'un backlog (pour calculer le rang d'une nouvelle story)
    long countByEpicProductBacklogId(Long productBacklogId);
}
