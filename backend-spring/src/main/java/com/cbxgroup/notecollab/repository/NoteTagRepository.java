package com.cbxgroup.notecollab.repository;

import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.NoteTag;
import com.cbxgroup.notecollab.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité NoteTag.
 * Gère la relation Many-to-Many entre Note et Tag.
 */
@Repository
public interface NoteTagRepository extends JpaRepository<NoteTag, Long> {
    
    /**
     * Trouve tous les tags d'une note spécifique.
     * @param note La note
     * @return Liste des NoteTag associés
     */
    List<NoteTag> findByNote(Note note);
    
    /**
     * Trouve toutes les notes ayant un tag spécifique.
     * @param tag Le tag
     * @return Liste des NoteTag associés
     */
    List<NoteTag> findByTag(Tag tag);
    
    /**
     * Vérifie si une association note-tag existe.
     * @param note La note
     * @param tag Le tag
     * @return Optional contenant le NoteTag s'il existe
     */
    Optional<NoteTag> findByNoteAndTag(Note note, Tag tag);
    
    /**
     * Supprime tous les tags d'une note.
     * @param note La note
     */
    @Modifying
    @Query("DELETE FROM NoteTag nt WHERE nt.note = :note")
    void deleteByNote(@Param("note") Note note);
    
    /**
     * Supprime une association spécifique note-tag.
     * @param note La note
     * @param tag Le tag
     */
    @Modifying
    @Query("DELETE FROM NoteTag nt WHERE nt.note = :note AND nt.tag = :tag")
    void deleteByNoteAndTag(@Param("note") Note note, @Param("tag") Tag tag);
}
