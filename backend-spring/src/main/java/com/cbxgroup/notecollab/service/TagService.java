package com.cbxgroup.notecollab.service;

import com.cbxgroup.notecollab.dto.TagDto;
import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.NoteTag;
import com.cbxgroup.notecollab.entity.Tag;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.repository.NoteRepository;
import com.cbxgroup.notecollab.repository.NoteTagRepository;
import com.cbxgroup.notecollab.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer les tags et leur association avec les notes.
 */
@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final NoteTagRepository noteTagRepository;
    private final NoteRepository noteRepository;

    /**
     * Récupère tous les tags disponibles.
     * @return Liste de tous les tags
     */
    @Transactional(readOnly = true)
    public List<TagDto> getAllTags() {
        return tagRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Récupère tous les tags d'un utilisateur (tags utilisés dans ses notes).
     * @param user L'utilisateur
     * @return Liste des tags utilisés par l'utilisateur
     */
    @Transactional(readOnly = true)
    public List<TagDto> getUserTags(User user) {
        // Récupérer toutes les notes de l'utilisateur
        List<Note> userNotes = noteRepository.findByOwner(user);
        
        // Récupérer tous les tags distincts de ces notes
        List<Tag> tags = new ArrayList<>();
        for (Note note : userNotes) {
            List<NoteTag> noteTags = noteTagRepository.findByNote(note);
            for (NoteTag noteTag : noteTags) {
                if (!tags.contains(noteTag.getTag())) {
                    tags.add(noteTag.getTag());
                }
            }
        }
        
        return tags.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les tags d'une note spécifique.
     * @param note La note
     * @return Liste des tags de la note
     */
    @Transactional(readOnly = true)
    public List<TagDto> getNoteTags(Note note) {
        return noteTagRepository.findByNote(note).stream()
                .map(noteTag -> convertToDto(noteTag.getTag()))
                .collect(Collectors.toList());
    }

    /**
     * Crée un nouveau tag ou retourne un tag existant.
     * @param label Le label du tag
     * @return Le tag créé ou existant
     */
    @Transactional
    public Tag getOrCreateTag(String label) {
        // Normaliser le label (trim et première lettre en majuscule)
        String normalizedLabel = normalizeLabel(label);
        
        // Chercher un tag existant (insensible à la casse)
        return tagRepository.findByLabelIgnoreCase(normalizedLabel)
                .orElseGet(() -> {
                    // Créer un nouveau tag s'il n'existe pas
                    Tag newTag = Tag.builder()
                            .label(normalizedLabel)
                            .build();
                    return tagRepository.save(newTag);
                });
    }

    /**
     * Associe des tags à une note.
     * Remplace tous les tags existants de la note.
     * @param note La note
     * @param tagLabels Liste des labels de tags
     */
    @Transactional
    public void setNoteTags(Note note, List<String> tagLabels) {
        // 1. Supprimer tous les tags existants de la note
        noteTagRepository.deleteByNote(note);
        
        // 2. Si aucun tag fourni, on s'arrête là
        if (tagLabels == null || tagLabels.isEmpty()) {
            return;
        }
        
        // 3. Ajouter les nouveaux tags
        for (String label : tagLabels) {
            if (label != null && !label.trim().isEmpty()) {
                // Créer ou récupérer le tag
                Tag tag = getOrCreateTag(label);
                
                // Créer l'association
                NoteTag noteTag = NoteTag.builder()
                        .note(note)
                        .tag(tag)
                        .build();
                noteTagRepository.save(noteTag);
            }
        }
    }

    /**
     * Ajoute un tag à une note (sans supprimer les tags existants).
     * @param note La note
     * @param tagLabel Le label du tag à ajouter
     */
    @Transactional
    public void addTagToNote(Note note, String tagLabel) {
        Tag tag = getOrCreateTag(tagLabel);
        
        // Vérifier si l'association existe déjà
        if (noteTagRepository.findByNoteAndTag(note, tag).isEmpty()) {
            NoteTag noteTag = NoteTag.builder()
                    .note(note)
                    .tag(tag)
                    .build();
            noteTagRepository.save(noteTag);
        }
    }

    /**
     * Retire un tag d'une note.
     * @param note La note
     * @param tagLabel Le label du tag à retirer
     */
    @Transactional
    public void removeTagFromNote(Note note, String tagLabel) {
        tagRepository.findByLabelIgnoreCase(tagLabel).ifPresent(tag -> {
            noteTagRepository.deleteByNoteAndTag(note, tag);
        });
    }

    /**
     * Supprime un tag complètement (et toutes ses associations).
     * @param tagId L'ID du tag
     */
    @Transactional
    public void deleteTag(Long tagId) {
        tagRepository.deleteById(tagId);
    }

    /**
     * Normalise un label de tag.
     * - Enlève les espaces en début et fin
     * - Met la première lettre en majuscule
     * @param label Le label brut
     * @return Le label normalisé
     */
    private String normalizeLabel(String label) {
        if (label == null || label.trim().isEmpty()) {
            return label;
        }
        String trimmed = label.trim();
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1);
    }

    /**
     * Convertit un Tag en TagDto.
     * @param tag L'entité Tag
     * @return Le DTO
     */
    private TagDto convertToDto(Tag tag) {
        return TagDto.builder()
                .id(tag.getId())
                .label(tag.getLabel())
                .usageCount(tag.getNoteTags().size())
                .build();
    }
}
