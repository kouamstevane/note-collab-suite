package com.cbxgroup.notecollab.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Entité représentant un utilisateur de l'application.
 * Chaque utilisateur peut créer des notes et partager/recevoir des notes.
 * 
 * Implémente UserDetails pour l'intégration avec Spring Security.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Relations
    
    /**
     * Liste des notes créées par cet utilisateur (propriétaire).
     * Relation One-to-Many : Un utilisateur peut créer plusieurs notes.
     */
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Note> ownedNotes = new ArrayList<>();

    /**
     * Liste des partages dont cet utilisateur est le destinataire.
     * Relation One-to-Many : Un utilisateur peut recevoir plusieurs partages.
     */
    @OneToMany(mappedBy = "sharedWithUser", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Share> receivedShares = new ArrayList<>();

    // Implémentation de UserDetails pour Spring Security

    /**
     * Retourne les autorités/rôles de l'utilisateur.
     * Pour l'instant, tous les utilisateurs ont le même rôle.
     * Extension future : ajouter une table Role ou un champ role dans User.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(); // Pas de rôles pour l'instant
    }

    /**
     * Retourne le mot de passe hashé.
     * Spring Security l'utilisera pour vérifier les credentials.
     */
    @Override
    public String getPassword() {
        return passwordHash;
    }

    /**
     * Retourne l'identifiant unique de l'utilisateur (email).
     * Spring Security l'utilisera comme username.
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Indique si le compte n'est pas expiré.
     * @return true (les comptes n'expirent pas dans notre système)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indique si le compte n'est pas verrouillé.
     * @return true (pas de système de verrouillage pour l'instant)
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Indique si les credentials ne sont pas expirés.
     * @return true (les mots de passe n'expirent pas)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indique si le compte est activé.
     * @return true (tous les comptes sont actifs)
     * Extension future : ajouter un champ "enabled" pour gérer l'activation par email
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}

