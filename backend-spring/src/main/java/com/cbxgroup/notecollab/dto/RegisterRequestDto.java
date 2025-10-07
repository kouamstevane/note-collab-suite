package com.cbxgroup.notecollab.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la requête d'inscription d'un nouvel utilisateur.
 * 
 * RÔLE DU DTO :
 * - Valide les données avant qu'elles n'atteignent la couche service
 * - Définit un contrat clair pour l'API (ce que le client doit envoyer)
 * - Sépare la structure de la requête de la structure de l'entité JPA
 * - Permet d'avoir des validations spécifiques à l'inscription
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequestDto {

    /**
     * Email de l'utilisateur (sera utilisé comme username).
     * 
     * Validations :
     * - Obligatoire (@NotBlank)
     * - Format email valide (@Email)
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;

    /**
     * Mot de passe en clair (sera hashé côté serveur).
     * 
     * Validations :
     * - Obligatoire (@NotBlank)
     * - Minimum 8 caractères (sécurité)
     * 
     * ⚠️ IMPORTANT : Le mot de passe en clair ne doit JAMAIS être stocké
     * ni retourné dans une réponse. Il est uniquement accepté en entrée
     * et immédiatement hashé avec BCrypt.
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    private String password;
}
