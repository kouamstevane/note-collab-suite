package com.cbxgroup.notecollab.controller;

import com.cbxgroup.notecollab.dto.CreateNoteDto;
import com.cbxgroup.notecollab.dto.NoteDto;
import com.cbxgroup.notecollab.dto.UpdateNoteDto;
import com.cbxgroup.notecollab.entity.Permission;
import com.cbxgroup.notecollab.entity.PublicLink;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.entity.Visibility;
import com.cbxgroup.notecollab.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des notes.
 * 
 * SÉCURITÉ :
 * Tous ces endpoints nécessitent une authentification JWT.
 * Configuré dans SecurityConfig : .anyRequest().authenticated()
 * 
 * RÉCUPÉRATION DE L'UTILISATEUR AUTHENTIFIÉ :
 * On utilise @AuthenticationPrincipal pour injecter automatiquement
 * l'utilisateur connecté dans chaque méthode.
 * 
 * AVANTAGES DE @AuthenticationPrincipal :
 * - ✅ Injection automatique par Spring Security
 * - ✅ Pas besoin de manipuler SecurityContextHolder
 * - ✅ Code plus propre et testable
 * - ✅ Type-safe (User, pas Object)
 */
@RestController
@RequestMapping("/api/v1/notes")
@RequiredArgsConstructor
@Tag(name = "Notes", description = "API de gestion des notes")
@SecurityRequirement(name = "bearerAuth")
public class NoteController {

    private final NoteService noteService;

    /**
     * Crée une nouvelle note.
     * 
     * EXEMPLE DE REQUÊTE :
     * POST /api/v1/notes
     * Authorization: Bearer eyJhbGci...
     * Content-Type: application/json
     * 
     * {
     *   "title": "Ma première note",
     *   "contentMd": "# Contenu en Markdown\n\nVoici ma note.",
     *   "visibility": "PRIVATE"
     * }
     * 
     * RÉPONSE (201 Created) :
     * {
     *   "id": 1,
     *   "title": "Ma première note",
     *   "contentMd": "# Contenu en Markdown...",
     *   "visibility": "PRIVATE",
     *   "ownerEmail": "user@example.com",
     *   "createdAt": "2024-10-04T15:30:00",
     *   "updatedAt": "2024-10-04T15:30:00"
     * }
     * 
     * @param createDto Les données de la note
     * @param currentUser L'utilisateur authentifié (injecté automatiquement)
     * @return La note créée
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Créer une nouvelle note",
        description = "Crée une note appartenant à l'utilisateur authentifié"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Note créée avec succès",
            content = @Content(schema = @Schema(implementation = NoteDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Données invalides (titre trop court, contenu trop long, etc.)"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié (token manquant ou invalide)"
        )
    })
    public ResponseEntity<NoteDto> createNote(
            @Valid @RequestBody CreateNoteDto createDto,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        NoteDto createdNote = noteService.createNote(createDto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdNote);
    }

    /**
     * Récupère toutes les notes de l'utilisateur authentifié avec recherche, filtrage et pagination.
     * 
     * EXEMPLES DE REQUÊTES :
     * 
     * 1. Sans paramètres (toutes les notes, page 1, 20 par page) :
     *    GET /api/v1/notes
     * 
     * 2. Avec pagination personnalisée :
     *    GET /api/v1/notes?page=0&size=5&sort=createdAt,desc
     * 
     * 3. Recherche dans le titre :
     *    GET /api/v1/notes?query=Java
     * 
     * 4. Filtrage par tag :
     *    GET /api/v1/notes?tag=Tutorial
     * 
     * 5. Filtrage par visibilité :
     *    GET /api/v1/notes?visibility=PRIVATE
     * 
     * 6. Combiné :
     *    GET /api/v1/notes?query=Spring&tag=Java&page=0&size=10
     * 
     * PARAMÈTRES DE PAGINATION :
     * - page : Numéro de page (0-indexed, défaut : 0)
     * - size : Nombre d'éléments par page (défaut : 20)
     * - sort : Tri (format : "champ,direction", ex: "createdAt,desc")
     * 
     * PARAMÈTRES DE REQUÊTE (RequestParam) :
     * @RequestParam accepte les paramètres GET dans l'URL :
     * - ?query=valeur → String query
     * - ?tag=valeur → String tag
     * - ?visibility=PRIVATE → Visibility visibility
     * 
     * required = false : Le paramètre est optionnel
     * Si absent, la valeur est null
     * 
     * OBJET PAGEABLE :
     * Spring injecte automatiquement un objet Pageable à partir des paramètres :
     * - page, size, sort de l'URL
     * - @PageableDefault définit les valeurs par défaut
     * 
     * RÉPONSE (200 OK) :
     * {
     *   "content": [
     *     {
     *       "id": 1,
     *       "title": "Ma première note",
     *       ...
     *     },
     *     ...
     *   ],
     *   "pageable": {
     *     "pageNumber": 0,
     *     "pageSize": 20,
     *     "sort": { ... }
     *   },
     *   "totalElements": 42,
     *   "totalPages": 3,
     *   "last": false,
     *   "first": true,
     *   "number": 0,
     *   "size": 20,
     *   "numberOfElements": 20,
     *   "empty": false
     * }
     * 
     * @param query Recherche dans le titre (optionnel)
     * @param tag Filtre par tag label (optionnel)
     * @param visibility Filtre par visibilité (optionnel)
     * @param pageable Configuration de pagination (page, size, sort)
     * @param currentUser L'utilisateur authentifié
     * @return Page de notes
     */
    @GetMapping
    @Operation(
        summary = "Récupérer toutes mes notes avec recherche et pagination",
        description = "Retourne les notes de l'utilisateur authentifié avec support de la recherche, filtrage et pagination"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Page de notes récupérée avec succès"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        )
    })
    public ResponseEntity<Page<NoteDto>> getAllNotes(
            @RequestParam(required = false) 
            @Parameter(description = "Recherche dans le titre") 
            String query,
            
            @RequestParam(required = false) 
            @Parameter(description = "Filtre par tag label") 
            String tag,
            
            @RequestParam(required = false) 
            @Parameter(description = "Filtre par visibilité (PRIVATE, SHARED, PUBLIC)") 
            Visibility visibility,
            
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            @Parameter(hidden = true)
            Pageable pageable,
            
            @Parameter(hidden = true) 
            @AuthenticationPrincipal User currentUser
    ) {
        Page<NoteDto> notes = noteService.getAllNotes(query, tag, visibility, pageable, currentUser);
        return ResponseEntity.ok(notes);
    }

    /**
     * Récupère une note par son ID.
     * 
     * EXEMPLE DE REQUÊTE :
     * GET /api/v1/notes/1
     * Authorization: Bearer eyJhbGci...
     * 
     * RÉPONSE (200 OK) :
     * {
     *   "id": 1,
     *   "title": "Ma première note",
     *   ...
     * }
     * 
     * SÉCURITÉ :
     * - Vérifie que la note appartient à l'utilisateur authentifié
     * - 403 Forbidden si la note appartient à quelqu'un d'autre
     * 
     * @param id L'ID de la note
     * @param currentUser L'utilisateur authentifié
     * @return La note
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Récupérer une note par ID",
        description = "Retourne les détails d'une note spécifique (seulement si elle appartient à l'utilisateur)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Note récupérée avec succès",
            content = @Content(schema = @Schema(implementation = NoteDto.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Accès interdit (la note appartient à un autre utilisateur)"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Note non trouvée"
        )
    })
    public ResponseEntity<NoteDto> getNoteById(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        NoteDto note = noteService.getNoteById(id, currentUser);
        return ResponseEntity.ok(note);
    }

    /**
     * Met à jour une note existante.
     * 
     * EXEMPLE DE REQUÊTE :
     * PUT /api/v1/notes/1
     * Authorization: Bearer eyJhbGci...
     * Content-Type: application/json
     * 
     * {
     *   "title": "Titre mis à jour"
     * }
     * 
     * Note : Seuls les champs fournis sont mis à jour (mise à jour partielle).
     * 
     * RÉPONSE (200 OK) :
     * {
     *   "id": 1,
     *   "title": "Titre mis à jour",
     *   "contentMd": "...",  // Inchangé
     *   ...
     * }
     * 
     * SÉCURITÉ :
     * - Vérifie que la note appartient à l'utilisateur authentifié
     * 
     * @param id L'ID de la note à mettre à jour
     * @param updateDto Les nouvelles données
     * @param currentUser L'utilisateur authentifié
     * @return La note mise à jour
     */
    @PutMapping("/{id}")
    @Operation(
        summary = "Mettre à jour une note",
        description = "Met à jour une note existante (seuls les champs fournis sont modifiés)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Note mise à jour avec succès",
            content = @Content(schema = @Schema(implementation = NoteDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Données invalides"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Accès interdit"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Note non trouvée"
        )
    })
    public ResponseEntity<NoteDto> updateNote(
            @PathVariable Long id,
            @Valid @RequestBody UpdateNoteDto updateDto,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        NoteDto updatedNote = noteService.updateNote(id, updateDto, currentUser);
        return ResponseEntity.ok(updatedNote);
    }

    /**
     * Supprime une note.
     * 
     * EXEMPLE DE REQUÊTE :
     * DELETE /api/v1/notes/1
     * Authorization: Bearer eyJhbGci...
     * 
     * RÉPONSE (204 No Content) :
     * (Pas de body, juste le statut 204)
     * 
     * SÉCURITÉ :
     * - Vérifie que la note appartient à l'utilisateur authentifié
     * 
     * @param id L'ID de la note à supprimer
     * @param currentUser L'utilisateur authentifié
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Supprimer une note",
        description = "Supprime définitivement une note"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Note supprimée avec succès"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Accès interdit"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Note non trouvée"
        )
    })
    public ResponseEntity<Void> deleteNote(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        noteService.deleteNote(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // ============================================================
    // ENDPOINTS DE PARTAGE
    // ============================================================

    /**
     * Partage une note avec un utilisateur.
     */
    @PostMapping("/{id}/share")
    @Operation(summary = "Partager une note avec un utilisateur")
    public ResponseEntity<Void> shareNote(
            @PathVariable Long id,
            @RequestBody ShareRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        noteService.shareNote(id, request.getEmail(), request.getPermission(), currentUser);
        return ResponseEntity.ok().build();
    }

    /**
     * Révoque un partage avec un utilisateur.
     */
    @DeleteMapping("/{id}/share")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Révoquer un partage")
    public ResponseEntity<Void> revokeShare(
            @PathVariable Long id,
            @RequestBody RevokeShareRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        noteService.revokeShare(id, request.getEmail(), currentUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Récupère la liste des utilisateurs avec qui une note est partagée.
     */
    @GetMapping("/{id}/shared-users")
    @Operation(summary = "Récupérer la liste des utilisateurs partagés")
    public ResponseEntity<List<String>> getSharedUsers(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        List<String> sharedUsers = noteService.getSharedUsers(id, currentUser);
        return ResponseEntity.ok(sharedUsers);
    }

    /**
     * Récupère toutes les notes partagées avec l'utilisateur authentifié.
     */
    @GetMapping("/shared-with-me")
    @Operation(summary = "Récupérer les notes partagées avec moi")
    public ResponseEntity<List<NoteDto>> getSharedWithMeNotes(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        List<NoteDto> sharedNotes = noteService.getSharedWithMeNotes(currentUser);
        return ResponseEntity.ok(sharedNotes);
    }

    /**
     * Génère un lien public pour une note.
     */
    @PostMapping("/{id}/public-link")
    @Operation(summary = "Générer un lien public")
    public ResponseEntity<PublicLinkResponse> generatePublicLink(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        PublicLink publicLink = noteService.generatePublicLink(id, currentUser);
        String url = "http://localhost:3000/p/" + publicLink.getUrlToken();
        return ResponseEntity.ok(new PublicLinkResponse(url));
    }

    /**
     * Récupère le lien public d'une note (s'il existe).
     */
    @GetMapping("/{id}/public-link")
    @Operation(summary = "Récupérer le lien public")
    public ResponseEntity<PublicLinkResponse> getPublicLink(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        PublicLink publicLink = noteService.getPublicLinkIfExists(id, currentUser);
        if (publicLink == null) {
            return ResponseEntity.notFound().build();
        }
        String url = "http://localhost:3000/p/" + publicLink.getUrlToken();
        return ResponseEntity.ok(new PublicLinkResponse(url));
    }

    /**
     * Révoque le lien public d'une note.
     */
    @DeleteMapping("/{id}/public-link")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Révoquer le lien public")
    public ResponseEntity<Void> revokePublicLink(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        noteService.revokePublicLink(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // ============================================================
    // CLASSES DTO POUR LES REQUÊTES
    // ============================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShareRequest {
        private String email;
        private Permission permission;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevokeShareRequest {
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PublicLinkResponse {
        private String url;
    }
}
