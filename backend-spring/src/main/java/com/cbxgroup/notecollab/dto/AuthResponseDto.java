package com.cbxgroup.notecollab.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la réponse d'authentification (register ou login).
 * 
 * CONTENU :
 * - Le token JWT que le client doit stocker et envoyer dans les prochaines requêtes
 * - Les informations de l'utilisateur connecté
 * 
 * UTILISATION CÔTÉ CLIENT :
 * 1. Le client reçoit cette réponse après register/login
 * 2. Il stocke le token dans localStorage ou sessionStorage
 * 3. Il ajoute le token dans le header de chaque requête :
 *    Authorization: Bearer {token}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {

    /**
     * Token JWT à utiliser pour les requêtes authentifiées.
     * Format : eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     * 
     * Le client doit l'envoyer dans le header :
     * Authorization: Bearer {ce token}
     */
    private String token;

    /**
     * Informations de l'utilisateur authentifié
     */
    private UserDto user;
}
