package com.cbxgroup.notecollab.service;

import com.cbxgroup.notecollab.dto.CreateNoteDto;
import com.cbxgroup.notecollab.dto.NoteDto;
import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.entity.Visibility;
import com.cbxgroup.notecollab.exception.ForbiddenException;
import com.cbxgroup.notecollab.exception.ResourceNotFoundException;
import com.cbxgroup.notecollab.repository.NoteRepository;
import com.cbxgroup.notecollab.repository.ShareRepository;
import com.cbxgroup.notecollab.repository.PublicLinkRepository;
import com.cbxgroup.notecollab.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour NoteService.
 * 
 * OBJECTIF :
 * Tester la logique métier du service SANS démarrer Spring.
 * 
 * @ExtendWith(MockitoExtension.class) :
 * - Active Mockito pour créer des mocks
 * - Initialise les annotations @Mock et @InjectMocks
 * 
 * @Mock :
 * - Crée un mock (objet simulé) de la dépendance
 * - Le mock ne fait RIEN par défaut (retourne null)
 * - On doit définir son comportement avec when()...thenReturn()
 * 
 * @InjectMocks :
 * - Crée une instance de la classe à tester
 * - Injecte automatiquement les mocks dans cette instance
 * 
 * PATTERN AAA (Arrange-Act-Assert) :
 * Chaque test suit cette structure :
 * 1. ARRANGE : Préparer les données et mocks
 * 2. ACT : Appeler la méthode à tester
 * 3. ASSERT : Vérifier le résultat
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - NoteService")
class NoteServiceTest {

    /**
     * Le repository est MOCKÉ (simulé).
     * On ne veut PAS appeler la vraie base de données.
     */
    @Mock
    private NoteRepository noteRepository;

    @Mock
    private ShareRepository shareRepository;

    @Mock
    private PublicLinkRepository publicLinkRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TagService tagService;

    /**
     * Le service à tester.
     * Les mocks sont automatiquement injectés dedans.
     */
    @InjectMocks
    private NoteService noteService;

    // Données de test réutilisables
    private User testUser;
    private User otherUser;
    private Note testNote;
    private CreateNoteDto createNoteDto;

    /**
     * Exécuté AVANT chaque test.
     * Initialise les données communes.
     */
    @BeforeEach
    void setUp() {
        // Utilisateur de test
        testUser = User.builder()
                .id(1L)
                .email("jean.dupont@example.com")
                .passwordHash("hashedPassword")
                .build();

        // Autre utilisateur (pour tester la sécurité)
        otherUser = User.builder()
                .id(2L)
                .email("other@example.com")
                .passwordHash("hashedPassword")
                .build();

        // Note de test
        testNote = Note.builder()
                .id(1L)
                .title("Test Note")
                .contentMd("# Test Content")
                .visibility(Visibility.PRIVATE)
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // DTO de création
        createNoteDto = CreateNoteDto.builder()
                .title("New Note")
                .contentMd("# New Content")
                .visibility(Visibility.PRIVATE)
                .build();
    }

    /**
     * TEST COMPLET : Création d'une note.
     * 
     * SCÉNARIO :
     * Un utilisateur crée une nouvelle note avec succès.
     * 
     * PATTERN AAA :
     * 1. ARRANGE : Préparer le DTO et mocker le repository
     * 2. ACT : Appeler createNote()
     * 3. ASSERT : Vérifier que le DTO retourné est correct
     */
    @Test
    @DisplayName("createNote() - Devrait créer une note avec succès")
    void createNote_ShouldReturnNoteDto_WhenValidInput() {
        // ARRANGE : Préparer les données
        // On prépare une note qui sera "sauvegardée"
        Note savedNote = Note.builder()
                .id(1L)
                .title(createNoteDto.getTitle())
                .contentMd(createNoteDto.getContentMd())
                .visibility(createNoteDto.getVisibility())
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // MOCK : Définir le comportement du repository
        // Quand save() est appelé avec n'importe quelle Note,
        // retourner savedNote
        when(noteRepository.save(any(Note.class))).thenReturn(savedNote);
        when(tagService.getNoteTags(any(Note.class))).thenReturn(Collections.emptyList());

        // ACT : Appeler la méthode à tester
        NoteDto result = noteService.createNote(createNoteDto, testUser);

        // ASSERT : Vérifier le résultat
        assertNotNull(result, "Le résultat ne doit pas être null");
        assertEquals("New Note", result.getTitle());
        assertEquals("# New Content", result.getContentMd());
        assertEquals(Visibility.PRIVATE, result.getVisibility());
        assertEquals("jean.dupont@example.com", result.getOwnerEmail());

        // VERIFY : Vérifier que le repository a été appelé
        verify(noteRepository, times(1)).save(any(Note.class));
    }

    /**
     * TEST : Récupération d'une note par ID (succès).
     */
    @Test
    @DisplayName("getNoteById() - Devrait retourner la note si elle appartient à l'utilisateur")
    void getNoteById_ShouldReturnNote_WhenUserIsOwner() {
        // ARRANGE
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));
        when(tagService.getNoteTags(any(Note.class))).thenReturn(Collections.emptyList());

        // ACT
        NoteDto result = noteService.getNoteById(1L, testUser);

        // ASSERT
        assertNotNull(result);
        assertEquals("Test Note", result.getTitle());
        assertEquals("jean.dupont@example.com", result.getOwnerEmail());

        // VERIFY
        verify(noteRepository, times(1)).findById(1L);
    }

    /**
     * TEST : Récupération d'une note inexistante.
     * 
     * VÉRIFIE QUE :
     * Une exception ResourceNotFoundException est lancée.
     */
    @Test
    @DisplayName("getNoteById() - Devrait lancer ResourceNotFoundException si la note n'existe pas")
    void getNoteById_ShouldThrowException_WhenNoteNotFound() {
        // ARRANGE
        when(noteRepository.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> noteService.getNoteById(999L, testUser))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Note non trouvée avec l'ID : 999");

        // VERIFY
        verify(noteRepository, times(1)).findById(999L);
    }

    /**
     * TEST DE SÉCURITÉ : Accès à une note d'un autre utilisateur.
     * 
     * SCÉNARIO :
     * User A tente d'accéder à une note de User B.
     * 
     * VÉRIFIE QUE :
     * Une exception ForbiddenException est lancée.
     */
    @Test
    @DisplayName("getNoteById() - Devrait lancer ForbiddenException si la note appartient à un autre utilisateur")
    void getNoteById_ShouldThrowForbiddenException_WhenUserIsNotOwner() {
        // ARRANGE
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));
        when(shareRepository.findByNoteAndSharedWithUser(testNote, otherUser))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        // otherUser tente d'accéder à testNote (qui appartient à testUser)
        assertThatThrownBy(() -> noteService.getNoteById(1L, otherUser))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("Vous n'êtes pas autorisé à accéder à cette note");

        // VERIFY
        verify(noteRepository, times(1)).findById(1L);
    }

    /**
     * TEST : Suppression d'une note (succès).
     */
    @Test
    @DisplayName("deleteNote() - Devrait supprimer la note si l'utilisateur est propriétaire")
    void deleteNote_ShouldDeleteNote_WhenUserIsOwner() {
        // ARRANGE
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));
        doNothing().when(noteRepository).delete(any(Note.class));

        // ACT
        noteService.deleteNote(1L, testUser);

        // ASSERT & VERIFY
        verify(noteRepository, times(1)).findById(1L);
        verify(noteRepository, times(1)).delete(testNote);
    }

    /**
     * TEST DE SÉCURITÉ : Suppression d'une note d'un autre utilisateur.
     */
    @Test
    @DisplayName("deleteNote() - Devrait lancer ForbiddenException si l'utilisateur n'est pas propriétaire")
    void deleteNote_ShouldThrowForbiddenException_WhenUserIsNotOwner() {
        // ARRANGE
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));

        // ACT & ASSERT
        assertThatThrownBy(() -> noteService.deleteNote(1L, otherUser))
                .isInstanceOf(ForbiddenException.class);

        // VERIFY : Le repository ne doit PAS être appelé pour delete
        verify(noteRepository, times(1)).findById(1L);
        verify(noteRepository, never()).delete(any(Note.class));
    }
}
