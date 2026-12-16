package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.EpicRequest;
import com.projet_agile.agile_project_manager.dto.response.EpicResponse;
import com.projet_agile.agile_project_manager.exception.BusinessRuleException;
import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.mapper.EpicMapper;
import com.projet_agile.agile_project_manager.model.Epic;
import com.projet_agile.agile_project_manager.model.ProductBacklog;
import com.projet_agile.agile_project_manager.model.UserStory;
import com.projet_agile.agile_project_manager.repository.EpicRepository;
import com.projet_agile.agile_project_manager.repository.ProductBacklogRepository;
import com.projet_agile.agile_project_manager.service.EpicService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EpicServiceImpl implements EpicService {

    private static final Logger log = LoggerFactory.getLogger(EpicServiceImpl.class);

    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final EpicMapper epicMapper;

    public EpicServiceImpl(EpicRepository epicRepository,
                           ProductBacklogRepository productBacklogRepository,
                           EpicMapper epicMapper) {
        this.epicRepository = epicRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.epicMapper = epicMapper;
    }

    @Override
    @Transactional
    public EpicResponse createEpic(Long productBacklogId, EpicRequest request) {
        ProductBacklog backlog = findBacklog(productBacklogId);

        // Le mapper remplit titre et description ; parDefaut reste à false.
        // Le rattachement au backlog est une décision du service.
        Epic epic = epicMapper.toEntity(request);
        epic.setProductBacklog(backlog);

        Epic saved = epicRepository.save(epic);
        log.info("Epic créé : id={}, titre={}, backlog={}",
                saved.getId(), saved.getTitre(), productBacklogId);
        return epicMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EpicResponse getEpic(Long id) {
        return epicMapper.toResponse(findEpic(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EpicResponse> getEpicsByBacklog(Long productBacklogId) {
        // On distingue « backlog inexistant » (404) de « backlog sans Epic » (liste vide)
        if (!productBacklogRepository.existsById(productBacklogId)) {
            throw new ResourceNotFoundException("Product Backlog introuvable : id=" + productBacklogId);
        }
        return epicRepository.findByProductBacklogId(productBacklogId).stream()
                .map(epicMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public EpicResponse updateEpic(Long id, EpicRequest request) {
        Epic epic = findEpic(id);

        // R1 : l'Epic par défaut ne peut pas être renommé
        if (epic.isParDefaut() && !epic.getTitre().equals(request.getTitre())) {
            throw new BusinessRuleException("L'Epic par défaut ne peut pas être renommé");
        }

        epic.setTitre(request.getTitre());
        epic.setDescription(request.getDescription());
        // Pas de save() : dirty checking

        log.info("Epic modifié : id={}", id);
        return epicMapper.toResponse(epic);
    }

    @Override
    @Transactional
    public void deleteEpic(Long id) {
        Epic epic = findEpic(id);

        // R1 : l'Epic par défaut ne peut pas être supprimé
        if (epic.isParDefaut()) {
            throw new BusinessRuleException("L'Epic par défaut ne peut pas être supprimé");
        }

        ProductBacklog backlog = epic.getProductBacklog();

        // L'Epic par défaut doit toujours exister. S'il manque, c'est un bug ou une
        // donnée corrompue, pas une erreur de l'utilisateur : IllegalStateException.
        Epic epicParDefaut = epicRepository
                .findByProductBacklogIdAndParDefautTrue(backlog.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun Epic par défaut pour le backlog id=" + backlog.getId()));

        // Les stories d'un Epic supprimé déménagent vers l'Epic par défaut
        int nombreDeStories = epic.getUserStories().size();
        for (UserStory story : epic.getUserStories()) {
            story.setEpic(epicParDefaut);
        }

        // Retirer l'Epic de la liste du backlog le supprime en base (orphanRemoval = true)
        backlog.getEpics().remove(epic);

        log.info("Epic supprimé : id={}, {} story(s) déplacée(s) vers l'Epic par défaut id={}",
                id, nombreDeStories, epicParDefaut.getId());
    }

    private Epic findEpic(Long id) {
        return epicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Epic introuvable : id=" + id));
    }

    private ProductBacklog findBacklog(Long id) {
        return productBacklogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product Backlog introuvable : id=" + id));
    }
}