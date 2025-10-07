package com.cbxgroup.notecollab.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Entité représentant la table de liaison entre Note et Tag.
 * 
 * POURQUOI UNE CLASSE D'ENTITÉ POUR CETTE RELATION MANY-TO-MANY ?
 * 
 * 1. CONTRÔLE EXPLICITE :
 *    - Permet de gérer manuellement la relation Many-to-Many au lieu d'utiliser @ManyToMany
 *    - Offre plus de flexibilité pour ajouter des colonnes supplémentaires dans le futur
 *      (ex: date_added, added_by, priority, etc.)
 * 
 * 2. CLÉS COMPOSITES :
 *    - Utilise une clé primaire composite (note_id + tag_id) via @IdClass
 *    - Garantit l'unicité : un tag ne peut être associé qu'une seule fois à une note
 * 
 * 3. ÉVOLUTIVITÉ :
 *    - Si demain on veut ajouter des métadonnées (qui a ajouté le tag, quand, etc.),
 *      on peut facilement ajouter des colonnes sans casser le modèle
 * 
 * 4. PERFORMANCE :
 *    - Permet d'optimiser les requêtes avec des index spécifiques
 *    - Facilite les opérations de suppression/ajout de tags
 * 
 * ALTERNATIVE : @ManyToMany simple
 * On aurait pu utiliser directement @ManyToMany dans Note et Tag, mais cette approche
 * serait moins flexible et moins explicite sur la structure de la base de données.
 */
@Entity
@Table(name = "note_tags")
@IdClass(NoteTagId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteTag {

    /**
     * Relation Many-to-One avec Note.
     * Plusieurs entrées NoteTag peuvent référencer la même note.
     * Cette relation fait partie de la clé primaire composite (@Id).
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    /**
     * Relation Many-to-One avec Tag.
     * Plusieurs entrées NoteTag peuvent référencer le même tag.
     * Cette relation fait partie de la clé primaire composite (@Id).
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tag_id", nullable = false)
    private Tag tag;

    // On peut ajouter ici des colonnes supplémentaires dans le futur, par exemple :
    // @CreationTimestamp
    // private LocalDateTime addedAt;
    // 
    // @ManyToOne
    // private User addedBy;
}
/**
 * Classe représentant la clé primaire composite de NoteTag.
 * Nécessaire pour @IdClass.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
class NoteTagId implements Serializable {
    private Long note;  // Correspond à l'id de Note
    private Long tag;   // Correspond à l'id de Tag
}


