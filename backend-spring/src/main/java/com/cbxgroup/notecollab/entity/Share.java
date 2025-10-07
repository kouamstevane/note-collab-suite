package com.cbxgroup.notecollab.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entité représentant le partage d'une note avec un utilisateur spécifique.
 * Permet de définir qui peut accéder à une note et avec quelles permissions.
 */
@Entity
@Table(name = "shares", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"note_id", "shared_with_user_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Share {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relation Many-to-One avec Note.
     * Une note peut être partagée avec plusieurs utilisateurs.
     * Plusieurs partages peuvent référencer la même note.
     */
    @NotNull(message = "La note à partager est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    /**
     * Relation Many-to-One avec User (utilisateur destinataire du partage).
     * Un utilisateur peut recevoir plusieurs partages de notes.
     * Plusieurs partages peuvent être destinés au même utilisateur.
     */
    @NotNull(message = "L'utilisateur destinataire est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shared_with_user_id", nullable = false)
    private User sharedWithUser;

    /**
     * Permission accordée pour ce partage.
     * Actuellement : READ uniquement.
     * Possibilité d'extension future : WRITE, ADMIN, etc.
     */
    @NotNull(message = "La permission est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Permission permission = Permission.READ;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

