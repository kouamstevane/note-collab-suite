package com.cbxgroup.notecollab.controller;

import com.cbxgroup.notecollab.dto.AuthResponseDto;
import com.cbxgroup.notecollab.dto.LoginRequestDto;
import com.cbxgroup.notecollab.dto.RegisterRequestDto;
import com.cbxgroup.notecollab.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur REST pour l'authentification des utilisateurs.
 * 
 * ENDPOINTS :
 * - POST /api/v1/auth/register : Inscription d'un nouvel utilisateur
 * - POST /api/v1/auth/login    : Connexion d'un utilisateur existant
 * 
 * SÉCURITÉ :
 * Ces endpoints sont PUBLICS (configurés dans SecurityConfig).
 * Pas besoin de JWT pour y accéder.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "API d'authentification - Inscription et connexion")
public class AuthController {

    private final AuthService authService;

    /**
     * Endpoint d'inscription d'un nouvel utilisateur.
     * 
     * EXEMPLE DE REQUÊTE :
     * POST /api/v1/auth/register
     * Content-Type: application/json
     * 
     * {
     *   "email": "user@example.com",
     *   "password": "monMotDePasse123"
     * }
     * 
     * RÉPONSE (201 Created) :
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "user": {
     *     "id": 1,
     *     "username": "user@example.com",
     *     "email": "user@example.com",
     *     "createdAt": "2025-10-06T05:52:21"
     *   }
     * }
     * 
     * VALIDATION :
     * - @Valid déclenche la validation des annotations dans RegisterRequestDto
     * - Si validation échoue, retourne automatiquement 400 Bad Request
     * 
     * @param request Les données d'inscription
     * @return Le token JWT et les infos utilisateur
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Inscription d'un nouvel utilisateur",
        description = "Crée un nouveau compte utilisateur et retourne un token JWT"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Utilisateur créé avec succès",
            content = @Content(schema = @Schema(implementation = AuthResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Données invalides (email déjà utilisé, mot de passe trop court, etc.)"
        )
    })
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
        AuthResponseDto response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint de connexion d'un utilisateur existant.
     * 
     * EXEMPLE DE REQUÊTE :
     * POST /api/v1/auth/login
     * Content-Type: application/json
     * 
     * {
     *   "email": "user@example.com",
     *   "password": "monMotDePasse123"
     * }
     * 
     * RÉPONSE (200 OK) :
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "user": {
     *     "id": 1,
     *     "username": "user@example.com",
     *     "email": "user@example.com",
     *     "createdAt": "2025-10-06T05:52:21"
     *   }
     * }
     * 
     * ERREURS POSSIBLES :
     * - 401 Unauthorized : Email ou mot de passe incorrect
     * - 400 Bad Request : Données de requête invalides
     * 
     * @param request Les credentials de connexion
     * @return Le token JWT et les infos utilisateur
     */
    @PostMapping("/login")
    @Operation(
        summary = "Connexion d'un utilisateur",
        description = "Authentifie un utilisateur et retourne un token JWT"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Authentification réussie",
            content = @Content(schema = @Schema(implementation = AuthResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Email ou mot de passe incorrect"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Données de requête invalides"
        )
    })
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        AuthResponseDto response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
