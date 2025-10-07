package com.cbxgroup.notecollab.controller;

import com.cbxgroup.notecollab.dto.TagDto;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des tags.
 * 
 * FONCTIONNALITÉS :
 * - Récupérer tous les tags
 * - Récupérer les tags d'un utilisateur
 * - Supprimer un tag
 */
@RestController
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
@Tag(name = "Tags", description = "API de gestion des tags")
@SecurityRequirement(name = "bearerAuth")
public class TagController {

    private final TagService tagService;

    /**
     * Récupère tous les tags disponibles.
     * 
     * EXEMPLE DE REQUÊTE :
     * GET /api/v1/tags
     * Authorization: Bearer eyJhbGci...
     * 
     * RÉPONSE (200 OK) :
     * [
     *   {
     *     "id": 1,
     *     "label": "Java",
     *     "usageCount": 5
     *   },
     *   {
     *     "id": 2,
     *     "label": "Spring",
     *     "usageCount": 3
     *   }
     * ]
     * 
     * @return Liste de tous les tags
     */
    @GetMapping
    @Operation(
        summary = "Récupérer tous les tags",
        description = "Retourne la liste complète de tous les tags disponibles dans le système"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Liste des tags récupérée avec succès"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        )
    })
    public ResponseEntity<List<TagDto>> getAllTags() {
        List<TagDto> tags = tagService.getAllTags();
        return ResponseEntity.ok(tags);
    }

    /**
     * Récupère les tags utilisés par l'utilisateur authentifié.
     * 
     * EXEMPLE DE REQUÊTE :
     * GET /api/v1/tags/my-tags
     * Authorization: Bearer eyJhbGci...
     * 
     * RÉPONSE (200 OK) :
     * [
     *   {
     *     "id": 1,
     *     "label": "Java",
     *     "usageCount": 5
     *   }
     * ]
     * 
     * @param currentUser L'utilisateur authentifié
     * @return Liste des tags de l'utilisateur
     */
    @GetMapping("/my-tags")
    @Operation(
        summary = "Récupérer mes tags",
        description = "Retourne les tags utilisés dans les notes de l'utilisateur authentifié"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Liste des tags récupérée avec succès"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        )
    })
    public ResponseEntity<List<TagDto>> getMyTags(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser
    ) {
        List<TagDto> tags = tagService.getUserTags(currentUser);
        return ResponseEntity.ok(tags);
    }

    /**
     * Supprime un tag (admin uniquement pour l'instant).
     * 
     * EXEMPLE DE REQUÊTE :
     * DELETE /api/v1/tags/1
     * Authorization: Bearer eyJhbGci...
     * 
     * RÉPONSE (204 No Content) :
     * (Pas de body)
     * 
     * @param id L'ID du tag à supprimer
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Supprimer un tag",
        description = "Supprime un tag et toutes ses associations avec les notes"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Tag supprimé avec succès"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Tag non trouvé"
        )
    })
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Crée un nouveau tag manuellement.
     * 
     * EXEMPLE DE REQUÊTE :
     * POST /api/v1/tags
     * Authorization: Bearer eyJhbGci...
     * Content-Type: application/json
     * 
     * {
     *   "label": "React"
     * }
     * 
     * RÉPONSE (201 Created) :
     * {
     *   "id": 5,
     *   "label": "React",
     *   "usageCount": 0
     * }
     * 
     * @param request La requête contenant le label du tag
     * @return Le tag créé
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Créer un tag",
        description = "Crée un nouveau tag (ou retourne le tag existant si le label existe déjà)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Tag créé avec succès"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Label invalide"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Non authentifié"
        )
    })
    public ResponseEntity<TagDto> createTag(@RequestBody CreateTagRequest request) {
        com.cbxgroup.notecollab.entity.Tag tag = tagService.getOrCreateTag(request.getLabel());
        TagDto tagDto = TagDto.builder()
                .id(tag.getId())
                .label(tag.getLabel())
                .usageCount(tag.getNoteTags().size())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(tagDto);
    }

    // ============================================================
    // CLASSES DTO POUR LES REQUÊTES
    // ============================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateTagRequest {
        private String label;
    }
}
