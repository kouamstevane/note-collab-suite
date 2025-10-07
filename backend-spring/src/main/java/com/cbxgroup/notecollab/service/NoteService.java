package com.cbxgroup.notecollab.service;

import com.cbxgroup.notecollab.dto.CreateNoteDto;
import com.cbxgroup.notecollab.dto.NoteDto;
import com.cbxgroup.notecollab.dto.UpdateNoteDto;
import com.cbxgroup.notecollab.entity.*;
import com.cbxgroup.notecollab.exception.ForbiddenException;
import com.cbxgroup.notecollab.exception.ResourceNotFoundException;
import com.cbxgroup.notecollab.repository.NoteRepository;
import com.cbxgroup.notecollab.repository.ShareRepository;
import com.cbxgroup.notecollab.repository.PublicLinkRepository;
import com.cbxgroup.notecollab.repository.UserRepository;
import com.cbxgroup.notecollab.specification.NoteSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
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
    private final ShareRepository shareRepository;
    private final PublicLinkRepository publicLinkRepository;
    private final UserRepository userRepository;
    private final TagService tagService;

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

        // 3. AJOUT DES TAGS
        if (createDto.getTagLabels() != null && !createDto.getTagLabels().isEmpty()) {
            tagService.setNoteTags(savedNote, createDto.getTagLabels());
        }

        // 4. CONVERSION EN DTO
        return convertToDto(savedNote);
    }

    /**
     * Récupère une note par son ID.
     * 
     * PROCESSUS :
     * 1. Charge la note depuis la base de données
     * 2. VÉRIFIE que l'utilisateur a accès (propriétaire OU partage)
     * 3. Si OK, retourne le DTO
     * 
     * SÉCURITÉ :
     * ✅ Vérification d'accès : OBLIGATOIRE
     * 
     * RÈGLE DE SÉCURITÉ :
     * Un utilisateur peut accéder à une note si :
     * - Il en est le propriétaire OU
     * - La note a été partagée avec lui
     * 
     * @param id L'ID de la note
     * @param currentUser L'utilisateur authentifié
     * @return NoteDto La note
     * @throws ResourceNotFoundException Si la note n'existe pas
     * @throws ForbiddenException Si l'utilisateur n'a pas accès
     */
    @Transactional(readOnly = true)
    public NoteDto getNoteById(Long id, User currentUser) {
        // 1. CHARGEMENT DE LA NOTE
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Note non trouvée avec l'ID : " + id
                ));

        // 2. ✅ VÉRIFICATION D'ACCÈS (PROPRIÉTÉ OU PARTAGE)
        checkAccess(note, currentUser);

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
        if (updateDto.getTagLabels() != null) {
            tagService.setNoteTags(note, updateDto.getTagLabels());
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
     * Partage une note avec un utilisateur.
     */
    @Transactional
    public void shareNote(Long noteId, String email, Permission permission, User currentUser) {
        // 1. Charger la note et vérifier la propriété
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'ID : " + noteId));
        checkOwnership(note, currentUser);

        // 2. Trouver l'utilisateur destinataire
        User sharedWithUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + email));

        // 3. Vérifier qu'on ne partage pas avec soi-même
        if (sharedWithUser.getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Vous ne pouvez pas partager une note avec vous-même");
        }

        // 4. Vérifier si le partage existe déjà
        if (shareRepository.findByNoteAndSharedWithUser(note, sharedWithUser).isPresent()) {
            throw new IllegalArgumentException("Cette note est déjà partagée avec cet utilisateur");
        }

        // 5. Créer le partage
        Share share = new Share();
        share.setNote(note);
        share.setSharedWithUser(sharedWithUser);
        share.setPermission(permission);
        shareRepository.save(share);

        // 6. Mettre à jour la visibilité
        if (note.getVisibility() == Visibility.PRIVATE) {
            note.setVisibility(Visibility.SHARED);
            noteRepository.save(note);
        }
    }

    /**
     * Révoque un partage.
     */
    @Transactional
    public void revokeShare(Long noteId, String email, User currentUser) {
        // 1. Charger la note et vérifier la propriété
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'ID : " + noteId));
        checkOwnership(note, currentUser);

        // 2. Trouver l'utilisateur
        User sharedWithUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + email));

        // 3. Supprimer le partage
        shareRepository.deleteByNoteAndSharedWithUser(note, sharedWithUser);
    }

    /**
     * Génère un lien public pour une note.
     */
    @Transactional
    public PublicLink generatePublicLink(Long noteId, User currentUser) {
        // 1. Charger la note et vérifier la propriété
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'ID : " + noteId));
        checkOwnership(note, currentUser);

        // 2. Vérifier si un lien existe déjà
        return publicLinkRepository.findByNote(note).orElseGet(() -> {
            // 3. Créer un nouveau lien
            PublicLink publicLink = new PublicLink();
            publicLink.setNote(note);
            publicLink.setUrlToken(UUID.randomUUID().toString());
            publicLink.setExpiresAt(null);
            PublicLink saved = publicLinkRepository.save(publicLink);

            // 4. Mettre à jour la visibilité
            note.setVisibility(Visibility.PUBLIC);
            noteRepository.save(note);

            return saved;
        });
    }

    /**
     * Révoque le lien public d'une note.
     */
    @Transactional
    public void revokePublicLink(Long noteId, User currentUser) {
        // 1. Charger la note et vérifier la propriété
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'ID : " + noteId));
        checkOwnership(note, currentUser);

        // 2. Supprimer le lien public
        publicLinkRepository.deleteByNote(note);
    }

    /**
     * Récupère une note publique par son token URL.
     */
    @Transactional(readOnly = true)
    public NoteDto getPublicNoteByToken(String urlToken) {
        // 1. Trouver le lien public
        PublicLink publicLink = publicLinkRepository.findByUrlToken(urlToken)
                .orElseThrow(() -> new ResourceNotFoundException("Lien public non trouvé ou expiré"));

        // 2. Vérifier si le lien est encore valide
        if (!publicLink.isValid()) {
            throw new ResourceNotFoundException("Ce lien public a expiré");
        }

        // 3. Retourner la note
        return convertToDto(publicLink.getNote());
    }

    /**
     * Récupère toutes les notes partagées avec l'utilisateur authentifié.
     */
    @Transactional(readOnly = true)
    public List<NoteDto> getSharedWithMeNotes(User currentUser) {
        List<Share> shares = shareRepository.findBySharedWithUser(currentUser);
        return shares.stream()
                .map(share -> convertToDto(share.getNote()))
                .collect(Collectors.toList());
    }

    /**
     * Récupère la liste des emails avec qui une note est partagée.
     */
    @Transactional(readOnly = true)
    public List<String> getSharedUsers(Long noteId, User currentUser) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'ID : " + noteId));
        checkOwnership(note, currentUser);

        List<Share> shares = shareRepository.findByNote(note);
        return shares.stream()
                .map(share -> share.getSharedWithUser().getEmail())
                .collect(Collectors.toList());
    }

    /**
     * Récupère le lien public d'une note (s'il existe).
     */
    @Transactional(readOnly = true)
    public PublicLink getPublicLinkIfExists(Long noteId, User currentUser) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'ID : " + noteId));
        checkOwnership(note, currentUser);

        return publicLinkRepository.findByNote(note).orElse(null);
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
     * ✅ MÉTHODE DE VÉRIFICATION D'ACCÈS (SÉCURITÉ).
     * 
     * RÔLE :
     * Vérifie si l'utilisateur a accès à une note, soit :
     * 1. Il en est le propriétaire OU
     * 2. La note a été partagée avec lui
     * 
     * PROCESSUS :
     * 1. Vérifie si l'utilisateur est le propriétaire → OK
     * 2. Sinon, vérifie s'il existe un partage avec cet utilisateur → OK
     * 3. Sinon → 403 Forbidden
     * 
     * USAGE :
     * - Pour la consultation des notes (lecture)
     * - Permet l'accès aux notes partagées
     * 
     * @param note La note à vérifier
     * @param currentUser L'utilisateur authentifié
     * @throws ForbiddenException Si l'utilisateur n'a pas accès
     */
    private void checkAccess(Note note, User currentUser) {
        // 1. Si c'est le propriétaire, accès OK
        if (note.getOwner().getId().equals(currentUser.getId())) {
            return;
        }

        // 2. Sinon, vérifier si la note est partagée avec lui
        boolean hasSharedAccess = shareRepository
                .findByNoteAndSharedWithUser(note, currentUser)
                .isPresent();

        if (!hasSharedAccess) {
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
                .tags(tagService.getNoteTags(note))
                .build();
    }
}
