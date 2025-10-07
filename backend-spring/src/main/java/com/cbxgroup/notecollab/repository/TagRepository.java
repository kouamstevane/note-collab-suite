package com.cbxgroup.notecollab.repository;

import com.cbxgroup.notecollab.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour l'entité Tag.
 * Gère les opérations CRUD sur les tags.
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    
    /**
     * Vérifie si un tag avec ce label existe déjà.
     * @param label Le label du tag
     * @return true si le tag existe, false sinon
     */
    boolean existsByLabel(String label);
    
    /**
     * Recherche un tag par son label (insensible à la casse).
     * @param label Le label du tag
     * @return Optional contenant le tag s'il existe
     */
    Optional<Tag> findByLabelIgnoreCase(String label);
}
