package com.cbxgroup.notecollab.dto;

import com.cbxgroup.notecollab.entity.Visibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour la réponse contenant les informations d'une note.
 * 
 * RÔLE :
 * - Représente une note retournée par l'API
 * - Contient uniquement les données nécessaires au client
 * - Ne contient PAS les relations JPA (owner, tags, etc.) pour éviter :
 *   * Les boucles infinies JSON
 *   * L'exposition de données sensibles
 *   * La surcharge du réseau
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteDto {

    /**
     * ID de la note.
     */
    private Long id;

    /**
     * Titre de la note.
     */
    private String title;

    /**
     * Contenu en Markdown.
     */
    private String contentMd;

    /**
     * Niveau de visibilité.
     */
    private Visibility visibility;

    /**
     * Email du propriétaire.
     * Utile pour afficher "Créé par john@example.com" dans l'UI.
     */
    private String ownerEmail;

    /**
     * Date de création.
     */
    private LocalDateTime createdAt;

    /**
     * Date de dernière modification.
     */
    private LocalDateTime updatedAt;
    
    /**
     * Liste des tags associés à cette note.
     */
    @Builder.Default
    private List<TagDto> tags = new ArrayList<>();
}
