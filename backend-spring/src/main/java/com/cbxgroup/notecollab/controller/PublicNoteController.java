package com.cbxgroup.notecollab.controller;

import com.cbxgroup.notecollab.dto.NoteDto;
import com.cbxgroup.notecollab.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur REST pour l'accès public aux notes.
 * 
 * SÉCURITÉ :
 * Ces endpoints sont accessibles SANS authentification.
 * Configuré dans SecurityConfig : .requestMatchers("/api/v1/p/**").permitAll()
 * 
 * USAGE :
 * Permet de consulter une note via un lien public partageable.
 * 
 * EXEMPLE D'URL :
 * http://localhost:3000/p/abc123-xyz456
 * → Appelle GET /api/v1/p/abc123-xyz456
 */
@RestController
@RequestMapping("/api/v1/p")
@RequiredArgsConstructor
@Tag(name = "Public Notes", description = "API publique pour consulter les notes partagées")
@CrossOrigin(origins = "*")
public class PublicNoteController {

    private final NoteService noteService;

    /**
     * Récupère une note publique par son token URL.
     * Accessible sans authentification.
     * 
     * EXEMPLE DE REQUÊTE :
     * GET /api/v1/p/abc123-xyz456-def789
     * 
     * RÉPONSE (200 OK) :
     * {
     *   "id": 1,
     *   "title": "Ma note publique",
     *   "contentMd": "# Contenu...",
     *   "visibility": "PUBLIC",
     *   "ownerEmail": "user@example.com",
     *   "createdAt": "2024-10-04T15:30:00",
     *   "updatedAt": "2024-10-04T15:30:00"
     * }
     * 
     * RÉPONSE (404 Not Found) :
     * {
     *   "message": "Lien public non trouvé ou expiré",
     *   "statusCode": 404
     * }
     * 
     * @param urlToken Le token URL du lien public
     * @return La note publique
     */
    @GetMapping("/{urlToken}")
    @Operation(
        summary = "Consulter une note publique",
        description = "Accède à une note via son lien public sans authentification"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Note publique récupérée avec succès"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Lien non trouvé ou expiré"
        )
    })
    public ResponseEntity<NoteDto> getPublicNote(
            @PathVariable @Parameter(description = "Token URL unique du lien public") String urlToken
    ) {
        NoteDto note = noteService.getPublicNoteByToken(urlToken);
        return ResponseEntity.ok(note);
    }
}
