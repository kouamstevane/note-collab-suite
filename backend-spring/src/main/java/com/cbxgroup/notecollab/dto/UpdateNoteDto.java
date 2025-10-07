package com.cbxgroup.notecollab.dto;

import com.cbxgroup.notecollab.entity.Visibility;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO pour la mise à jour d'une note existante.
 * 
 * DIFFÉRENCE AVEC CreateNoteDto :
 * - Tous les champs sont optionnels (on met à jour uniquement ce qui est fourni)
 * - Si un champ est null, il n'est pas modifié
 * - Permet des mises à jour partielles (PATCH-like avec PUT)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateNoteDto {

    /**
     * Nouveau titre (optionnel).
     * Si fourni, doit respecter les mêmes contraintes que lors de la création.
     */
    @Size(min = 3, max = 255, message = "Le titre doit contenir entre 3 et 255 caractères")
    private String title;

    /**
     * Nouveau contenu (optionnel).
     * Si fourni, doit respecter la limite de 50 000 caractères.
     */
    @Size(max = 50000, message = "Le contenu ne peut pas dépasser 50 000 caractères")
    private String contentMd;

    /**
     * Nouvelle visibilité (optionnel).
     */
    private Visibility visibility;
    
    /**
     * Nouveaux tags (optionnel).
     * Si fourni, remplace complètement la liste des tags existants.
     * Si null, les tags ne sont pas modifiés.
     */
    private List<String> tagLabels;
}
