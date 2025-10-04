package com.cbxgroup.notecollab.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la requête de connexion.
 * 
 * DIFFÉRENCE AVEC RegisterRequestDto :
 * - Pas de validation de longueur sur le password (l'utilisateur peut se tromper)
 * - Structure identique mais sémantique différente (login vs register)
 * - Permet d'ajouter des champs spécifiques au login dans le futur (ex: remember me)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequestDto {

    /**
     * Email de l'utilisateur.
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;

    /**
     * Mot de passe en clair.
     * Pas de validation de taille ici car si l'utilisateur se trompe,
     * on veut quand même essayer de l'authentifier et retourner un message d'erreur clair.
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
}
