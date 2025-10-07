package com.cbxgroup.notecollab.repository;

import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.Share;
import com.cbxgroup.notecollab.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour gérer les partages de notes entre utilisateurs.
 */
@Repository
public interface ShareRepository extends JpaRepository<Share, Long> {
    
    /**
     * Trouve tous les partages d'une note.
     * 
     * @param note La note
     * @return Liste des partages de cette note
     */
    List<Share> findByNote(Note note);
    
    /**
     * Trouve toutes les notes partagées avec un utilisateur.
     * 
     * @param user L'utilisateur
     * @return Liste des partages reçus par cet utilisateur
     */
    List<Share> findBySharedWithUser(User user);
    
    /**
     * Trouve un partage spécifique entre une note et un utilisateur.
     * 
     * @param note La note
     * @param user L'utilisateur
     * @return Optional contenant le partage si trouvé
     */
    Optional<Share> findByNoteAndSharedWithUser(Note note, User user);
    
    /**
     * Supprime un partage entre une note et un utilisateur.
     * 
     * @param note La note
     * @param user L'utilisateur
     */
    @Transactional
    void deleteByNoteAndSharedWithUser(Note note, User user);
}
