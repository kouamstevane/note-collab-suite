package com.cbxgroup.notecollab.controller;

import com.cbxgroup.notecollab.dto.CreateNoteDto;
import com.cbxgroup.notecollab.dto.NoteDto;
import com.cbxgroup.notecollab.dto.UpdateNoteDto;
import com.cbxgroup.notecollab.entity.User;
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
import lombok.RequiredArgsConstructor;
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
     * Récupère toutes les notes de l'utilisateur authentifié.
     * 
     * EXEMPLE DE REQUÊTE :
     * GET /api/v1/notes
     * Authorization: Bearer eyJhbGci...
     * 
     * RÉPONSE (200 OK) :
     * [
     *   {
     *     "id": 1,
     *     "title": "Ma première note",
     *     "contentMd": "...",
     *     "visibility": "PRIVATE",
     *     "ownerEmail": "user@example.com",
     *     "createdAt": "2024-10-04T15:30:00",
     *     "updatedAt": "2024-10-04T15:30:00"
     *   },
     *   ...
     * ]
     * 
     * @param currentUser L'utilisateur authentifié
     * @return Liste des notes de l'utilisateur
     */
    @GetMapping
    @Operation(
        summary = "Récupérer toutes mes notes",
        description = "Retourne toutes les notes de l'utilisateur authentifié, triées par date de création"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Liste des notes récupérée avec succès"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        )
    })
    public ResponseEntity<List<NoteDto>> getAllMyNotes(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        List<NoteDto> notes = noteService.getAllMyNotes(currentUser);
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
}
