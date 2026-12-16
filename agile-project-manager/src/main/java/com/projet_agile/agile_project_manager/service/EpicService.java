package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.EpicRequest;
import com.projet_agile.agile_project_manager.dto.response.EpicResponse;

import java.util.List;

public interface EpicService {

    // Crée un Epic dans le Product Backlog donné
    EpicResponse createEpic(Long productBacklogId, EpicRequest request);

    // Renvoie un Epic, ou lève ResourceNotFoundException
    EpicResponse getEpic(Long id);

    // Renvoie tous les Epics d'un Product Backlog
    List<EpicResponse> getEpicsByBacklog(Long productBacklogId);

    // Modifie un Epic (l'Epic par défaut ne peut pas être renommé)
    EpicResponse updateEpic(Long id, EpicRequest request);

    // Supprime un Epic et déplace ses stories vers l'Epic par défaut
    // (l'Epic par défaut ne peut pas être supprimé)
    void deleteEpic(Long id);
}