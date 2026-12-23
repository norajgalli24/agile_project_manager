package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.CritereAcceptationRequest;
import com.projet_agile.agile_project_manager.dto.response.CritereAcceptationResponse;
import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.mapper.CritereAcceptationMapper;
import com.projet_agile.agile_project_manager.model.CritereAcceptation;
import com.projet_agile.agile_project_manager.model.UserStory;
import com.projet_agile.agile_project_manager.repository.CritereAcceptationRepository;
import com.projet_agile.agile_project_manager.repository.UserStoryRepository;
import com.projet_agile.agile_project_manager.service.CritereAcceptationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CritereAcceptationServiceImpl implements CritereAcceptationService {

    private static final Logger log = LoggerFactory.getLogger(CritereAcceptationServiceImpl.class);

    private final CritereAcceptationRepository critereRepository;
    private final UserStoryRepository userStoryRepository;
    private final CritereAcceptationMapper critereMapper;

    public CritereAcceptationServiceImpl(CritereAcceptationRepository critereRepository,
                                         UserStoryRepository userStoryRepository,
                                         CritereAcceptationMapper critereMapper) {
        this.critereRepository = critereRepository;
        this.userStoryRepository = userStoryRepository;
        this.critereMapper = critereMapper;
    }

    @Override
    public CritereAcceptationResponse createCritere(Long userStoryId, CritereAcceptationRequest request) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new ResourceNotFoundException("User Story introuvable : id=" + userStoryId));

        CritereAcceptation critere = critereMapper.toEntity(request);
        critere.setUserStory(story);

        CritereAcceptation saved = critereRepository.save(critere);
        log.info("Critère d'acceptation créé : id={}, userStoryId={}", saved.getId(), userStoryId);
        return critereMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CritereAcceptationResponse> getCriteresByUserStory(Long userStoryId) {
        if (!userStoryRepository.existsById(userStoryId)) {
            throw new ResourceNotFoundException("User Story introuvable : id=" + userStoryId);
        }

        List<CritereAcceptation> criteres = critereRepository.findByUserStoryId(userStoryId);
        List<CritereAcceptationResponse> responses = new ArrayList<>();
        for (CritereAcceptation critere : criteres) {
            responses.add(critereMapper.toResponse(critere));
        }
        return responses;
    }

    @Override
    public CritereAcceptationResponse updateCritere(Long critereId, CritereAcceptationRequest request) {
        CritereAcceptation critere = findCritere(critereId);
        critere.setDescription(request.getDescription());

        log.info("Critère d'acceptation modifié : id={}", critereId);
        return critereMapper.toResponse(critere);
    }

    @Override
    public CritereAcceptationResponse validerCritere(Long critereId, boolean valide) {
        CritereAcceptation critere = findCritere(critereId);
        critere.setValide(valide);

        log.info("Critère d'acceptation id={} -> valide={}", critereId, valide);
        return critereMapper.toResponse(critere);
    }

    @Override
    public void deleteCritere(Long critereId) {
        CritereAcceptation critere = findCritere(critereId);
        critereRepository.delete(critere);
        log.info("Critère d'acceptation supprimé : id={}", critereId);
    }

    private CritereAcceptation findCritere(Long critereId) {
        return critereRepository.findById(critereId)
                .orElseThrow(() -> new ResourceNotFoundException("Critère d'acceptation introuvable : id=" + critereId));
    }
}
