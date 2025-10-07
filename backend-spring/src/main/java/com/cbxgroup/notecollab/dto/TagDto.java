package com.cbxgroup.notecollab.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour représenter un tag.
 * Utilisé dans les réponses API pour afficher les tags.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagDto {
    
    /**
     * ID du tag.
     */
    private Long id;
    
    /**
     * Label du tag (nom affiché).
     */
    private String label;
    
    /**
     * Nombre de notes utilisant ce tag (optionnel).
     */
    private Integer usageCount;
}
