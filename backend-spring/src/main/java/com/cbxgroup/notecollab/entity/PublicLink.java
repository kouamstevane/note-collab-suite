package com.cbxgroup.notecollab.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entité représentant un lien public pour accéder à une note.
 * Permet de partager une note avec n'importe qui via une URL unique et sécurisée.
 */
@Entity
@Table(name = "public_links")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relation One-to-One avec Note.
     * Une note peut avoir au maximum un lien public actif.
     * Un lien public appartient à une seule note.
     * 
     * @JoinColumn : Spécifie que cette table contient la clé étrangère "note_id"
     * (côté propriétaire de la relation One-to-One).
     * 
     * unique = true : Garantit qu'une note ne peut avoir qu'un seul lien public.
     */
    @NotNull(message = "La note associée est obligatoire")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false, unique = true)
    private Note note;

    /**
     * Token unique et sécurisé pour l'URL publique.
     * Exemple : https://app.com/public/abc123xyz456
     * 
     * Ce token doit être généré de manière aléatoire et sécurisée (UUID, hash, etc.)
     */
    @NotBlank(message = "Le token URL est obligatoire")
    @Column(name = "url_token", nullable = false, unique = true, length = 100)
    private String urlToken;

    /**
     * Date d'expiration du lien public (optionnel).
     * Si null, le lien n'expire jamais.
     * Si défini, le lien devient invalide après cette date.
     */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Vérifie si le lien public est encore valide.
     * @return true si le lien n'a pas expiré, false sinon
     */
    @Transient
    public boolean isValid() {
        return expiresAt == null || LocalDateTime.now().isBefore(expiresAt);
    }
}

