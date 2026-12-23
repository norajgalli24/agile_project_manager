package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.UserStoryRequest;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import com.projet_agile.agile_project_manager.exception.BusinessRuleException;
import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.mapper.UserStoryMapper;
import com.projet_agile.agile_project_manager.model.CritereAcceptation;
import com.projet_agile.agile_project_manager.model.Epic;
import com.projet_agile.agile_project_manager.model.UserStory;
import com.projet_agile.agile_project_manager.model.enums.Priorite;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import com.projet_agile.agile_project_manager.repository.EpicRepository;
import com.projet_agile.agile_project_manager.repository.ProductBacklogRepository;
import com.projet_agile.agile_project_manager.repository.UserStoryRepository;
import com.projet_agile.agile_project_manager.service.UserStoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserStoryServiceImpl implements UserStoryService {

    private static final Logger log = LoggerFactory.getLogger(UserStoryServiceImpl.class);

    private final UserStoryRepository userStoryRepository;
    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final UserStoryMapper userStoryMapper;

    public UserStoryServiceImpl(UserStoryRepository userStoryRepository,
                                EpicRepository epicRepository,
                                ProductBacklogRepository productBacklogRepository,
                                UserStoryMapper userStoryMapper) {
        this.userStoryRepository = userStoryRepository;
        this.epicRepository = epicRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.userStoryMapper = userStoryMapper;
    }

    @Override
    @Transactional
    public UserStoryResponse createUserStory(Long productBacklogId, UserStoryRequest request) {
        checkBacklogExists(productBacklogId);

        // Le mapper remplit les champs simples ; le service décide du reste
        UserStory story = userStoryMapper.toEntity(request);
        story.setEpic(resolveEpic(productBacklogId, request.getEpicId()));
        story.setStatut(Statut.TO_DO);

        // Les rangs sont toujours 1..N sans trou : le prochain rang est N + 1.
        // Le client ne choisit pas le rang (le champ rang de la requête est ignoré).
        long nombreDeStories = userStoryRepository.countByEpicProductBacklogId(productBacklogId);
        story.setRang((int) nombreDeStories + 1);

        UserStory saved = userStoryRepository.save(story);
        log.info("User Story créée : id={}, titre={}, rang={}, epic={}",
                saved.getId(), saved.getTitre(), saved.getRang(), saved.getEpic().getId());
        return userStoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStoryResponse getUserStory(Long id) {
        return userStoryMapper.toResponse(findStory(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponse> getUserStories(Long productBacklogId, Statut statut,
                                                  Priorite priorite, Long epicId) {
        checkBacklogExists(productBacklogId);

        // La requête renvoie déjà les stories triées par rang ; on filtre ensuite en Java
        return userStoryRepository.findByEpicProductBacklogIdOrderByRangAsc(productBacklogId).stream()
                .filter(s -> statut == null || s.getStatut() == statut)
                .filter(s -> priorite == null || s.getPriorite() == priorite)
                .filter(s -> epicId == null || s.getEpic().getId().equals(epicId))
                .map(userStoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserStoryResponse updateUserStory(Long id, UserStoryRequest request) {
        UserStory story = findStory(id);

        story.setTitre(request.getTitre());
        story.setDescription(request.getDescription());
        story.setPriorite(request.getPriorite());
        story.setValeurMetier(request.getValeurMetier());
        story.setStoryPoints(request.getStoryPoints());
        // Si une liste de critères est fournie, on remplace la liste existante
        if (request.getCriteresAcceptation() != null) {
            story.getCriteresAcceptation().clear();
            for (String desc : request.getCriteresAcceptation()) {
                CritereAcceptation critere = new CritereAcceptation();
                critere.setDescription(desc);
                critere.setUserStory(story);
                story.getCriteresAcceptation().add(critere);
            }
        }
        // Le statut et le rang ne se modifient pas ici : ils ont leurs méthodes dédiées

        // epicId vide = l'Epic ne change pas ; sinon on déplace (même backlog obligatoire)
        if (request.getEpicId() != null && !request.getEpicId().equals(story.getEpic().getId())) {
            story.setEpic(resolveEpic(backlogIdOf(story), request.getEpicId()));
        }

        log.info("User Story modifiée : id={}", id);
        return userStoryMapper.toResponse(story);
    }

    @Override
    @Transactional
    public UserStoryResponse changeStatus(Long id, Statut statut) {
        if (statut == null) {
            throw new BusinessRuleException("Le statut est obligatoire");
        }
        UserStory story = findStory(id);
        Statut ancien = story.getStatut();
        story.setStatut(statut);

        log.info("Statut de la User Story id={} : {} -> {}", id, ancien, statut);
        return userStoryMapper.toResponse(story);
    }

    @Override
    @Transactional
    public UserStoryResponse changeRang(Long id, int nouveauRang) {
        if (nouveauRang < 1) {
            throw new BusinessRuleException("Le rang doit être supérieur ou égal à 1");
        }
        UserStory story = findStory(id);

        // 1. Toutes les stories du backlog, dans l'ordre actuel
        List<UserStory> ordonnees = new ArrayList<>(
                userStoryRepository.findByEpicProductBacklogIdOrderByRangAsc(backlogIdOf(story)));

        // 2. On retire la story, puis on la réinsère à sa nouvelle place
        //    (au-delà de la fin, elle va simplement en dernière position)
        ordonnees.remove(story);
        int index = Math.min(nouveauRang, ordonnees.size() + 1) - 1;
        ordonnees.add(index, story);

        // 3. On renumérote 1..N
        renumeroter(ordonnees);

        log.info("User Story id={} placée au rang {}", id, story.getRang());
        return userStoryMapper.toResponse(story);
    }

    @Override
    @Transactional
    public void deleteUserStory(Long id) {
        UserStory story = findStory(id);

        // Règle R10 (proposée) : une story en sprint doit d'abord en être retirée
        if (story.getSprintBacklog() != null) {
            throw new BusinessRuleException(
                    "La User Story est dans un sprint : retirez-la du sprint avant de la supprimer");
        }

        // On referme le trou laissé dans les rangs
        List<UserStory> restantes = new ArrayList<>(
                userStoryRepository.findByEpicProductBacklogIdOrderByRangAsc(backlogIdOf(story)));
        restantes.remove(story);
        renumeroter(restantes);

        userStoryRepository.delete(story);
        log.info("User Story supprimée : id={}", id);
    }

    // ----- Méthodes utilitaires -----

    private UserStory findStory(Long id) {
        return userStoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User Story introuvable : id=" + id));
    }

    private void checkBacklogExists(Long productBacklogId) {
        if (!productBacklogRepository.existsById(productBacklogId)) {
            throw new ResourceNotFoundException("Product Backlog introuvable : id=" + productBacklogId);
        }
    }

    // Le backlog d'une story se retrouve via son Epic : UserStory -> Epic -> ProductBacklog
    private Long backlogIdOf(UserStory story) {
        return story.getEpic().getProductBacklog().getId();
    }

    // Renvoie l'Epic demandé, ou l'Epic par défaut si epicId est null
    private Epic resolveEpic(Long productBacklogId, Long epicId) {
        if (epicId == null) {
            return epicRepository.findByProductBacklogIdAndParDefautTrue(productBacklogId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Aucun Epic par défaut pour le backlog id=" + productBacklogId));
        }
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic introuvable : id=" + epicId));
        if (!epic.getProductBacklog().getId().equals(productBacklogId)) {
            throw new BusinessRuleException(
                    "L'Epic id=" + epicId + " n'appartient pas au Product Backlog id=" + productBacklogId);
        }
        return epic;
    }

    // Donne les rangs 1, 2, 3... dans l'ordre de la liste
    private void renumeroter(List<UserStory> stories) {
        for (int i = 0; i < stories.size(); i++) {
            stories.get(i).setRang(i + 1);
        }
    }
}