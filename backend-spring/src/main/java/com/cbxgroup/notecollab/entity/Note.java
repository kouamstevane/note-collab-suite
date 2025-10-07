package com.cbxgroup.notecollab.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une note.
 * Une note appartient à un utilisateur (owner) et peut contenir du contenu en Markdown.
 */
@Entity
@Table(name = "notes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relation Many-to-One avec User.
     * Une note appartient à un seul utilisateur (propriétaire).
     * Plusieurs notes peuvent appartenir au même utilisateur.
     * 
     * @JoinColumn : Spécifie la colonne de clé étrangère "owner_id" dans la table notes.
     * nullable = false : Un propriétaire est obligatoire pour chaque note.
     */
    @NotNull(message = "Le propriétaire de la note est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @NotBlank(message = "Le titre est obligatoire")
    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "content_md", columnDefinition = "TEXT")
    private String contentMd;

    /**
     * Niveau de visibilité de la note.
     * @Enumerated(EnumType.STRING) : Stocke la valeur textuelle (PRIVATE, SHARED, PUBLIC) 
     * plutôt que l'ordinal numérique pour plus de clarté en base de données.
     */
    @NotNull(message = "La visibilité est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Visibility visibility = Visibility.PRIVATE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Relations
    
    /**
     * Relation Many-to-Many avec Tag via la table de liaison NoteTag.
     * Une note peut avoir plusieurs tags et un tag peut être associé à plusieurs notes.
     * 
     * mappedBy = "note" : Indique que la relation est gérée par l'attribut "note" 
     * dans l'entité NoteTag (côté inverse de la relation).
     * 
     * cascade = CascadeType.ALL : Toutes les opérations (persist, merge, remove, etc.) 
     * sont propagées aux NoteTag associés.
     * 
     * orphanRemoval = true : Si un NoteTag est retiré de cette liste, 
     * il sera automatiquement supprimé de la base de données.
     */
    @OneToMany(mappedBy = "note", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<NoteTag> noteTags = new ArrayList<>();

    /**
     * Liste des partages de cette note avec d'autres utilisateurs.
     * Relation One-to-Many : Une note peut être partagée avec plusieurs utilisateurs.
     */
    @OneToMany(mappedBy = "note", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Share> shares = new ArrayList<>();

    /**
     * Lien public associé à cette note (si elle est publique).
     * Relation One-to-One : Une note peut avoir au maximum un lien public.
     */
    @OneToOne(mappedBy = "note", cascade = CascadeType.ALL, orphanRemoval = true)
    private PublicLink publicLink;

    // Méthodes utilitaires pour gérer les relations bidirectionnelles
    
    /**
     * Ajoute un tag à cette note en créant une nouvelle entrée NoteTag.
     */
    public void addTag(Tag tag) {
        NoteTag noteTag = NoteTag.builder()
                .note(this)
                .tag(tag)
                .build();
        noteTags.add(noteTag);
        tag.getNoteTags().add(noteTag);
    }

    /**
     * Retire un tag de cette note.
     */
    public void removeTag(Tag tag) {
        noteTags.removeIf(noteTag -> 
            noteTag.getNote().equals(this) && noteTag.getTag().equals(tag)
        );
    }
}

