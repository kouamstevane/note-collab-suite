package com.cbxgroup.notecollab.repository;

import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.PublicLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Repository pour gérer les liens publics des notes.
 */
@Repository
public interface PublicLinkRepository extends JpaRepository<PublicLink, Long> {
    
    /**
     * Trouve un lien public par son token URL.
     * 
     * @param urlToken Le token URL unique
     * @return Optional contenant le lien public si trouvé
     */
    Optional<PublicLink> findByUrlToken(String urlToken);
    
    /**
     * Trouve un lien public par la note associée.
     * 
     * @param note La note
     * @return Optional contenant le lien public si trouvé
     */
    Optional<PublicLink> findByNote(Note note);
    
    /**
     * Supprime un lien public associé à une note.
     * 
     * @param note La note
     */
    @Transactional
    void deleteByNote(Note note);
}
