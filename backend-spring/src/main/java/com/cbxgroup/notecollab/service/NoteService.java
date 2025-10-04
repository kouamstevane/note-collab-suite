package com.cbxgroup.notecollab.service;

import com.cbxgroup.notecollab.dto.CreateNoteDto;
import com.cbxgroup.notecollab.dto.NoteDto;
import com.cbxgroup.notecollab.dto.UpdateNoteDto;
import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.entity.Visibility;
import com.cbxgroup.notecollab.exception.ForbiddenException;
import com.cbxgroup.notecollab.exception.ResourceNotFoundException;
import com.cbxgroup.notecollab.repository.NoteRepository;
import com.cbxgroup.notecollab.specification.NoteSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service gérant la logique métier des notes.
 * 
 * SÉCURITÉ :
 * Chaque méthode vérifie que l'utilisateur authentifié a le droit
 * d'effectuer l'opération demandée (propriété de la note).
 */
@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;

    /**
     * Crée une nouvelle note pour l'utilisateur authentifié.
     * 
     * PROCESSUS :
     * 1. Crée l'entité Note
     * 2. Associe l'utilisateur comme propriétaire
     * 3. Sauvegarde en base de données
     * 4. Convertit en DTO et retourne
     * 
     * SÉCURITÉ :
     * - Pas de vérification nécessaire (l'utilisateur crée sa propre note)
     * - Le propriétaire est forcé à l'utilisateur authentifié
     * 
     * @param createDto Les données de la note à créer
     * @param currentUser L'utilisateur authentifié (injecté par le controller)
     * @return NoteDto La note créée
     */
    @Transactional
    public NoteDto createNote(CreateNoteDto createDto, User currentUser) {
        // 1. CRÉATION DE L'ENTITÉ NOTE
        Note note = Note.builder()
                .title(createDto.getTitle())
                .contentMd(createDto.getContentMd())
                .visibility(createDto.getVisibility())
                .owner(currentUser)  // Association au propriétaire
                .build();

        // 2. SAUVEGARDE EN BASE DE DONNÉES
        Note savedNote = noteRepository.save(note);

        // 3. CONVERSION EN DTO
        return convertToDto(savedNote);
    }

    /**
     * Récupère une note par son ID.
     * 
     * PROCESSUS :
     * 1. Charge la note depuis la base de données
     * 2. VÉRIFIE que la note appartient à l'utilisateur authentifié
     * 3. Si OK, retourne le DTO
     * 
     * SÉCURITÉ :
     * ✅ Vérification de propriété : OBLIGATOIRE
     * 
     * RÈGLE DE SÉCURITÉ :
     * Un utilisateur ne peut accéder QU'À SES PROPRES notes.
     * 
     * @param id L'ID de la note
     * @param currentUser L'utilisateur authentifié
     * @return NoteDto La note
     * @throws ResourceNotFoundException Si la note n'existe pas
     * @throws ForbiddenException Si la note n'appartient pas à l'utilisateur
     */
    @Transactional(readOnly = true)
    public NoteDto getNoteById(Long id, User currentUser) {
        // 1. CHARGEMENT DE LA NOTE
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Note non trouvée avec l'ID : " + id
                ));

        // 2. ✅ VÉRIFICATION DE PROPRIÉTÉ (SÉCURITÉ)
        checkOwnership(note, currentUser);

        // 3. CONVERSION ET RETOUR
        return convertToDto(note);
    }

    /**
     * Récupère toutes les notes de l'utilisateur authentifié (simple, sans pagination).
     * 
     * SÉCURITÉ :
     * ✅ Pas de vérification nécessaire car on filtre par propriétaire
     * 
     * @param currentUser L'utilisateur authentifié
     * @return Liste des notes de l'utilisateur
     */
    @Transactional(readOnly = true)
    public List<NoteDto> getAllMyNotes(User currentUser) {
        // Récupère uniquement les notes de l'utilisateur actuel
        List<Note> notes = noteRepository.findByOwnerOrderByCreatedAtDesc(currentUser);
        
        // Convertit chaque note en DTO
        return notes.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Recherche et filtre les notes avec pagination.
     * 
     * FONCTIONNALITÉS :
     * - Recherche par query (dans le titre)
     * - Filtrage par tag
     * - Filtrage par visibilité
     * - Pagination et tri
     * 
     * CONSTRUCTION DYNAMIQUE DE LA REQUÊTE :
     * On utilise les Specifications JPA pour composer dynamiquement la requête.
     * Seuls les filtres fournis sont appliqués.
     * 
     * EXEMPLE D'UTILISATION :
     * 1. Sans filtre : getAllNotes(null, null, null, pageable, user)
     *    → Retourne toutes les notes de l'utilisateur
     * 
     * 2. Avec query : getAllNotes("Java", null, null, pageable, user)
     *    → Notes contenant "Java" dans le titre
     * 
     * 3. Avec tag : getAllNotes(null, "Tutorial", null, pageable, user)
     *    → Notes ayant le tag "Tutorial"
     * 
     * 4. Combiné : getAllNotes("Java", "Tutorial", "PRIVATE", pageable, user)
     *    → Notes avec "Java" dans le titre ET tag "Tutorial" ET visibilité PRIVATE
     * 
     * SÉCURITÉ :
     * ✅ Filtre TOUJOURS par propriétaire (hasOwner est obligatoire)
     * 
     * PAGINATION :
     * - Page : Numéro de page (0-indexed)
     * - Size : Nombre d'éléments par page
     * - Sort : Tri (ex: "createdAt,desc")
     * 
     * RÉPONSE :
     * Page<NoteDto> contient :
     * - content : Liste des notes de la page actuelle
     * - totalElements : Nombre total d'éléments
     * - totalPages : Nombre total de pages
     * - number : Numéro de la page actuelle
     * - size : Taille de la page
     * 
     * @param query Recherche dans le titre (optionnel)
     * @param tag Filtre par tag label (optionnel)
     * @param visibility Filtre par visibilité (optionnel)
     * @param pageable Configuration de pagination et tri
     * @param currentUser L'utilisateur authentifié
     * @return Page de notes correspondant aux critères
     */
    @Transactional(readOnly = true)
    public Page<NoteDto> getAllNotes(
            String query,
            String tag,
            Visibility visibility,
            Pageable pageable,
            User currentUser
    ) {
        // CONSTRUCTION DYNAMIQUE DE LA REQUÊTE
        
        // 1. Filtre obligatoire : propriétaire
        // Garantit que l'utilisateur ne voit QUE ses notes
        Specification<Note> spec = Specification.where(NoteSpecification.hasOwner(currentUser));

        // 2. Ajout des filtres optionnels
        
        // Si query fourni : recherche dans le titre
        if (query != null && !query.trim().isEmpty()) {
            spec = spec.and(NoteSpecification.titleContains(query));
        }

        // Si tag fourni : filtre par tag
        if (tag != null && !tag.trim().isEmpty()) {
            spec = spec.and(NoteSpecification.hasTag(tag));
        }

        // Si visibility fourni : filtre par visibilité
        if (visibility != null) {
            spec = spec.and(NoteSpecification.hasVisibility(visibility));
        }

        // 3. EXÉCUTION DE LA REQUÊTE avec pagination
        // findAll(Specification, Pageable) retourne une Page<Note>
        Page<Note> notePage = noteRepository.findAll(spec, pageable);

        // 4. CONVERSION EN DTO
        // map() transforme chaque Note en NoteDto
        return notePage.map(this::convertToDto);
    }

    /**
     * Met à jour une note existante.
     * 
     * PROCESSUS :
     * 1. Charge la note
     * 2. VÉRIFIE la propriété
     * 3. Met à jour les champs fournis (mise à jour partielle)
     * 4. Sauvegarde
     * 
     * SÉCURITÉ :
     * ✅ Vérification de propriété : OBLIGATOIRE
     * 
     * MISE À JOUR PARTIELLE :
     * Seuls les champs non-null dans updateDto sont mis à jour.
     * Permet de modifier uniquement le titre sans toucher au contenu, par exemple.
     * 
     * @param id L'ID de la note à mettre à jour
     * @param updateDto Les nouvelles données
     * @param currentUser L'utilisateur authentifié
     * @return NoteDto La note mise à jour
     * @throws ResourceNotFoundException Si la note n'existe pas
     * @throws ForbiddenException Si la note n'appartient pas à l'utilisateur
     */
    @Transactional
    public NoteDto updateNote(Long id, UpdateNoteDto updateDto, User currentUser) {
        // 1. CHARGEMENT DE LA NOTE
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Note non trouvée avec l'ID : " + id
                ));

        // 2. ✅ VÉRIFICATION DE PROPRIÉTÉ (SÉCURITÉ)
        checkOwnership(note, currentUser);

        // 3. MISE À JOUR DES CHAMPS (uniquement si fournis)
        if (updateDto.getTitle() != null) {
            note.setTitle(updateDto.getTitle());
        }
        if (updateDto.getContentMd() != null) {
            note.setContentMd(updateDto.getContentMd());
        }
        if (updateDto.getVisibility() != null) {
            note.setVisibility(updateDto.getVisibility());
        }

        // 4. SAUVEGARDE (updatedAt est mis à jour automatiquement)
        Note updatedNote = noteRepository.save(note);

        // 5. CONVERSION ET RETOUR
        return convertToDto(updatedNote);
    }

    /**
     * Supprime une note.
     * 
     * PROCESSUS :
     * 1. Charge la note
     * 2. VÉRIFIE la propriété
     * 3. Supprime de la base de données
     * 
     * SÉCURITÉ :
     * ✅ Vérification de propriété : OBLIGATOIRE
     * 
     * @param id L'ID de la note à supprimer
     * @param currentUser L'utilisateur authentifié
     * @throws ResourceNotFoundException Si la note n'existe pas
     * @throws ForbiddenException Si la note n'appartient pas à l'utilisateur
     */
    @Transactional
    public void deleteNote(Long id, User currentUser) {
        // 1. CHARGEMENT DE LA NOTE
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Note non trouvée avec l'ID : " + id
                ));

        // 2. ✅ VÉRIFICATION DE PROPRIÉTÉ (SÉCURITÉ)
        checkOwnership(note, currentUser);

        // 3. SUPPRESSION
        noteRepository.delete(note);
    }

    /**
     * ✅ MÉTHODE DE VÉRIFICATION DE PROPRIÉTÉ (SÉCURITÉ).
     * 
     * RÔLE CRITIQUE :
     * Cette méthode est la CLEF DE LA SÉCURITÉ de notre API.
     * Elle vérifie que l'utilisateur authentifié est bien le propriétaire de la note.
     * 
     * PROCESSUS :
     * 1. Compare l'ID du propriétaire de la note avec l'ID de l'utilisateur authentifié
     * 2. Si différent, lance une ForbiddenException (403)
     * 3. Si identique, ne fait rien (validation OK)
     * 
     * POURQUOI C'EST IMPORTANT :
     * Sans cette vérification, n'importe quel utilisateur authentifié pourrait :
     * - Lire les notes des autres
     * - Modifier les notes des autres
     * - Supprimer les notes des autres
     * 
     * EXEMPLE D'ATTAQUE SANS CETTE VÉRIFICATION :
     * 1. User A (ID=1) crée une note (ID=10)
     * 2. User B (ID=2) est connecté
     * 3. User B envoie : DELETE /api/v1/notes/10
     * 4. Sans vérification : la note de User A serait supprimée ! ❌
     * 5. Avec vérification : 403 Forbidden ✅
     * 
     * @param note La note à vérifier
     * @param currentUser L'utilisateur authentifié
     * @throws ForbiddenException Si l'utilisateur n'est pas le propriétaire
     */
    private void checkOwnership(Note note, User currentUser) {
        if (!note.getOwner().getId().equals(currentUser.getId())) {
            throw new ForbiddenException(
                    "Vous n'êtes pas autorisé à accéder à cette note"
            );
        }
    }

    /**
     * Convertit une entité Note en NoteDto.
     * 
     * RÔLE :
     * - Transforme l'entité JPA en DTO pour la réponse API
     * - Sélectionne uniquement les champs à exposer
     * - Évite les problèmes de sérialisation JSON (relations, lazy loading)
     * 
     * @param note L'entité Note
     * @return NoteDto Le DTO
     */
    private NoteDto convertToDto(Note note) {
        return NoteDto.builder()
                .id(note.getId())
                .title(note.getTitle())
                .contentMd(note.getContentMd())
                .visibility(note.getVisibility())
                .ownerEmail(note.getOwner().getEmail())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
