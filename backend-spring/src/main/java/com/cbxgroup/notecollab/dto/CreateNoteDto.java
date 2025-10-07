package com.cbxgroup.notecollab.dto;

import com.cbxgroup.notecollab.entity.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour la création d'une nouvelle note.
 * 
 * VALIDATIONS :
 * - Titre : obligatoire, minimum 3 caractères
 * - Contenu : optionnel, maximum 50 000 caractères
 * - Visibilité : obligatoire, valeur par défaut PRIVATE
 * - Tags : optionnel, liste de labels de tags
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateNoteDto {

    /**
     * Titre de la note.
     * 
     * Validations :
     * - Obligatoire (@NotBlank)
     * - Minimum 3 caractères
     * - Maximum 255 caractères (limite de la base de données)
     */
    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 3, max = 255, message = "Le titre doit contenir entre 3 et 255 caractères")
    private String title;

    /**
     * Contenu de la note en Markdown.
     * 
     * Validations :
     * - Optionnel (peut être null ou vide)
     * - Maximum 50 000 caractères (limite métier)
     */
    @Size(max = 50000, message = "Le contenu ne peut pas dépasser 50 000 caractères")
    private String contentMd;

    /**
     * Niveau de visibilité de la note.
     * 
     * Valeurs possibles :
     * - PRIVATE : Visible uniquement par le propriétaire (défaut)
     * - SHARED : Partagée avec des utilisateurs spécifiques
     * - PUBLIC : Accessible via un lien public
     */
    @NotNull(message = "La visibilité est obligatoire")
    @Builder.Default
    private Visibility visibility = Visibility.PRIVATE;
    
    /**
     * Liste des labels de tags à associer à la note.
     * Si un tag n'existe pas, il sera créé automatiquement.
     */
    @Builder.Default
    private List<String> tagLabels = new ArrayList<>();
}
