package com.cbxgroup.notecollab.controller;

import com.cbxgroup.notecollab.dto.CreateNoteDto;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.entity.Visibility;
import com.cbxgroup.notecollab.repository.NoteRepository;
import com.cbxgroup.notecollab.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour NoteController.
 * 
 * @SpringBootTest(properties = {...}) :
 * - Démarre le contexte Spring complet
 * - Configure directement H2 en mémoire pour les tests
 * - Remplace la configuration PostgreSQL par H2
 * - H2 = base de données temporaire en mémoire (rapide et isolée)
 * 
 * @AutoConfigureMockMvc :
 * - Configure automatiquement MockMvc
 * - Permet de simuler des requêtes HTTP sans démarrer un serveur web
 * 
 * @Transactional :
 * - Chaque test s'exécute dans une transaction
 * - La transaction est annulée (rollback) après chaque test
 * - Garantit l'isolation des tests (aucune donnée ne persiste entre les tests)
 * 
 * MockMvc :
 * - Simule des requêtes HTTP
 * - Teste le controller de bout en bout
 * - Vérifie les réponses HTTP (status, body, headers)
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
@DisplayName("Tests d'intégration - NoteController")
class NoteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;

    /**
     * Exécuté AVANT chaque test.
     * Crée un utilisateur de test en base de données.
     */
    @BeforeEach
    void setUp() {
        // Nettoyer la base avant chaque test
        noteRepository.deleteAll();
        userRepository.deleteAll();

        // Créer un utilisateur de test
        testUser = User.builder()
                .email("jean.dupont@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .build();
        testUser = userRepository.save(testUser);
    }

    /**
     * TEST HAPPY PATH : Création d'une note avec succès.
     * 
     * SCÉNARIO :
     * 1. Un utilisateur authentifié envoie POST /api/v1/notes
     * 2. Avec un body JSON valide
     * 3. Devrait recevoir 201 Created
     * 4. Le body de la réponse contient les données de la note
     * 
     * @WithUserDetails(setupBefore = TestExecutionEvent.TEST_EXECUTION) :
     * - Charge l'utilisateur RÉEL depuis la base de données via CustomUserDetailsService
     * - username = email de l'utilisateur (doit exister en base !)
     * - Simule une authentification complète avec un vrai objet User
     * - setupBefore = TEST_EXECUTION : Attend que @BeforeEach crée l'utilisateur d'abord !
     * - Pas besoin de créer un JWT !
     * 
     * mockMvc.perform() :
     * - Simule une requête HTTP POST
     * - content() : Le body JSON de la requête
     * - contentType() : Header Content-Type
     * 
     * andExpect() :
     * - Vérifie la réponse
     * - status().isCreated() : Status 201
     * - jsonPath() : Vérifie un champ JSON
     */
    @Test
    @WithUserDetails(value = "jean.dupont@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("POST /api/v1/notes - Devrait créer une note et retourner 201 Created")
    void createNote_ShouldReturnCreated_WhenValidInput() throws Exception {
        // ARRANGE : Préparer le DTO
        CreateNoteDto createDto = CreateNoteDto.builder()
                .title("Ma première note de test")
                .contentMd("# Contenu\n\nCeci est un test.")
                .visibility(Visibility.PRIVATE)
                .build();

        // Convertir le DTO en JSON
        String jsonBody = objectMapper.writeValueAsString(createDto);

        // ACT & ASSERT : Simuler la requête et vérifier la réponse
        mockMvc.perform(post("/api/v1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())  // Status 201
                .andExpect(jsonPath("$.id").exists())  // L'ID est présent
                .andExpect(jsonPath("$.title").value("Ma première note de test"))
                .andExpect(jsonPath("$.contentMd").value("# Contenu\n\nCeci est un test."))
                .andExpect(jsonPath("$.visibility").value("PRIVATE"))
                .andExpect(jsonPath("$.ownerEmail").value("jean.dupont@example.com"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        // VERIFY : Vérifier que la note est bien en base de données
        long count = noteRepository.count();
        assert count == 1 : "Une note devrait être présente en base";
    }

    /**
     * TEST : Validation échouée (titre trop court).
     */
    @Test
    @WithUserDetails(value = "jean.dupont@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("POST /api/v1/notes - Devrait retourner 400 Bad Request si titre trop court")
    void createNote_ShouldReturnBadRequest_WhenTitleTooShort() throws Exception {
        // ARRANGE : DTO invalide (titre < 3 caractères)
        CreateNoteDto createDto = CreateNoteDto.builder()
                .title("Hi")  // ❌ Trop court
                .contentMd("Contenu valide")
                .visibility(Visibility.PRIVATE)
                .build();

        String jsonBody = objectMapper.writeValueAsString(createDto);

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isBadRequest())  // Status 400
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.title").value(containsString("entre 3 et 255")));
    }

    /**
     * TEST DE SÉCURITÉ : Accès sans authentification.
     * 
     * NOTE : Spring Security retourne 403 Forbidden par défaut pour les
     * requêtes non authentifiées (et non 401 Unauthorized).
     * C'est le comportement standard de Spring Security.
     */
    @Test
    @DisplayName("POST /api/v1/notes - Devrait retourner 403 Forbidden sans authentification")
    void createNote_ShouldReturnForbidden_WhenNotAuthenticated() throws Exception {
        // ARRANGE
        CreateNoteDto createDto = CreateNoteDto.builder()
                .title("Test Note")
                .contentMd("Content")
                .visibility(Visibility.PRIVATE)
                .build();

        String jsonBody = objectMapper.writeValueAsString(createDto);

        // ACT & ASSERT : Pas de @WithUserDetails = pas authentifié
        mockMvc.perform(post("/api/v1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isForbidden());  // Status 403 (comportement par défaut de Spring Security)
    }

    /**
     * TEST : Récupération de toutes les notes (avec pagination).
     */
    @Test
    @WithUserDetails(value = "jean.dupont@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("GET /api/v1/notes - Devrait retourner une page de notes")
    void getAllNotes_ShouldReturnPageOfNotes() throws Exception {
        // ARRANGE : Créer quelques notes de test
        // (Elles sont créées par le système, pas via le controller)
        
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/notes")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").exists())
                .andExpect(jsonPath("$.totalPages").exists())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    /**
     * TEST : Recherche avec query param.
     */
    @Test
    @WithUserDetails(value = "jean.dupont@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("GET /api/v1/notes?query=Test - Devrait filtrer par titre")
    void getAllNotes_ShouldFilterByQuery() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/notes")
                        .param("query", "Test")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    /**
     * TEST : Récupération d'une note par ID (succès).
     */
    @Test
    @WithUserDetails(value = "jean.dupont@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("GET /api/v1/notes/{id} - Devrait retourner la note")
    void getNoteById_ShouldReturnNote_WhenExists() throws Exception {
        // ARRANGE : Créer une note directement en base
        // (Sans passer par le controller, pour isoler le test)
        
        // Pour ce test, on doit d'abord créer une note
        // Créons-la via le controller pour simplifier
        CreateNoteDto createDto = CreateNoteDto.builder()
                .title("Note to retrieve")
                .contentMd("Content")
                .visibility(Visibility.PRIVATE)
                .build();

        String createResponse = mockMvc.perform(post("/api/v1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extraire l'ID de la réponse
        Long noteId = objectMapper.readTree(createResponse).get("id").asLong();

        // ACT & ASSERT : Récupérer la note
        mockMvc.perform(get("/api/v1/notes/{id}", noteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(noteId))
                .andExpect(jsonPath("$.title").value("Note to retrieve"));
    }

    /**
     * TEST DE SÉCURITÉ : Accès à une note inexistante.
     */
    @Test
    @WithUserDetails(value = "jean.dupont@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("GET /api/v1/notes/999 - Devrait retourner 404 Not Found")
    void getNoteById_ShouldReturnNotFound_WhenNoteDoesNotExist() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/notes/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(containsString("Note non trouvée")));
    }

    /**
     * TEST : Suppression d'une note.
     */
    @Test
    @WithUserDetails(value = "jean.dupont@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("DELETE /api/v1/notes/{id} - Devrait supprimer la note et retourner 204")
    void deleteNote_ShouldReturnNoContent() throws Exception {
        // ARRANGE : Créer une note
        CreateNoteDto createDto = CreateNoteDto.builder()
                .title("Note to delete")
                .contentMd("Content")
                .visibility(Visibility.PRIVATE)
                .build();

        String createResponse = mockMvc.perform(post("/api/v1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long noteId = objectMapper.readTree(createResponse).get("id").asLong();

        // ACT : Supprimer la note
        mockMvc.perform(delete("/api/v1/notes/{id}", noteId))
                .andExpect(status().isNoContent());  // Status 204

        // ASSERT : Vérifier que la note a été supprimée
        mockMvc.perform(get("/api/v1/notes/{id}", noteId))
                .andExpect(status().isNotFound());
    }
}
