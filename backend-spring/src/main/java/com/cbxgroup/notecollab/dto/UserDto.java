package com.cbxgroup.notecollab.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO pour les informations utilisateur (sans données sensibles).
 * Utilisé dans les réponses API pour éviter d'exposer le hash du mot de passe.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    /**
     * Identifiant unique de l'utilisateur
     */
    private Long id;

    /**
     * Nom d'utilisateur (utilise l'email pour l'instant)
     */
    private String username;

    /**
     * Email de l'utilisateur
     */
    private String email;

    /**
     * Date de création du compte
     */
    private LocalDateTime createdAt;
}
