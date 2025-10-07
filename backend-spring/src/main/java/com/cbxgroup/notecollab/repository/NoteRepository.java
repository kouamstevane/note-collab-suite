package com.cbxgroup.notecollab.repository;

import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Note.
 * Spring Data JPA génère automatiquement les implémentations.
 * 
 * JpaSpecificationExecutor :
 * - Ajoute le support des Specifications pour les requêtes dynamiques
 * - Fournit findAll(Specification, Pageable) pour la pagination
 */
@Repository
public interface NoteRepository extends JpaRepository<Note, Long>, JpaSpecificationExecutor<Note> {

    /**
     * Récupère toutes les notes d'un utilisateur spécifique.
     * 
     * Spring Data JPA génère automatiquement la requête :
     * SELECT * FROM notes WHERE owner_id = ?
     * 
     * @param owner Le propriétaire des notes
     * @return Liste des notes appartenant à cet utilisateur
     */
    List<Note> findByOwner(User owner);

    /**
     * Récupère toutes les notes d'un utilisateur triées par date de création.
     * 
     * @param owner Le propriétaire
     * @return Notes triées de la plus récente à la plus ancienne
     */
    List<Note> findByOwnerOrderByCreatedAtDesc(User owner);

    /**
     * Récupère une note spécifique appartenant à un utilisateur.
     * Utile pour vérifier que l'utilisateur est bien le propriétaire.
     * 
     * @param id L'ID de la note
     * @param owner Le propriétaire
     * @return Optional contenant la note si elle existe et appartient à l'utilisateur
     */
    Optional<Note> findByIdAndOwner(Long id, User owner);

    /**
     * Vérifie si une note existe et appartient à un utilisateur.
     * 
     * @param id L'ID de la note
     * @param owner Le propriétaire
     * @return true si la note existe et appartient à l'utilisateur
     */
    boolean existsByIdAndOwner(Long id, User owner);
}
