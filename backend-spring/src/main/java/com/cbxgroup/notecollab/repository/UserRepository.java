package com.cbxgroup.notecollab.repository;

import com.cbxgroup.notecollab.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour l'entité User.
 * Spring Data JPA génère automatiquement les implémentations des méthodes CRUD.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Recherche un utilisateur par son email.
     * Utilisé par Spring Security pour l'authentification.
     * 
     * @param email L'email de l'utilisateur
     * @return Optional contenant l'utilisateur s'il existe
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si un utilisateur existe avec cet email.
     * Utile pour vérifier les doublons lors de l'inscription.
     * 
     * @param email L'email à vérifier
     * @return true si un utilisateur existe avec cet email
     */
    boolean existsByEmail(String email);
}
