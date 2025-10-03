package com.cbxgroup.notecollab.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un tag/étiquette.
 * Les tags permettent de catégoriser et organiser les notes.
 */
@Entity
@Table(name = "tags")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le label du tag est obligatoire")
    @Column(nullable = false, unique = true, length = 50)
    private String label;

    /**
     * Relations Many-to-Many avec les notes via la table de liaison NoteTag.
     * Un tag peut être associé à plusieurs notes.
     */
    @OneToMany(mappedBy = "tag", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<NoteTag> noteTags = new ArrayList<>();
}

