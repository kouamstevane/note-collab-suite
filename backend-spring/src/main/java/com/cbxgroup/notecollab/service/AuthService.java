package com.cbxgroup.notecollab.service;

import com.cbxgroup.notecollab.dto.AuthResponseDto;
import com.cbxgroup.notecollab.dto.LoginRequestDto;
import com.cbxgroup.notecollab.dto.RegisterRequestDto;
import com.cbxgroup.notecollab.dto.UserDto;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.repository.UserRepository;
import com.cbxgroup.notecollab.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service gérant l'authentification des utilisateurs (inscription et connexion).
 * 
 * RESPONSABILITÉS :
 * - Inscription : Valider, hasher le mot de passe, sauvegarder, générer JWT
 * - Connexion : Authentifier, générer JWT
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Inscrit un nouvel utilisateur.
     * 
     * PROCESSUS :
     * 1. Vérifie que l'email n'existe pas déjà
     * 2. Hashe le mot de passe avec BCrypt
     * 3. Crée et sauvegarde le nouvel utilisateur
     * 4. Génère un token JWT
     * 5. Retourne le token au client
     * 
     * SÉCURITÉ :
     * - Le mot de passe en clair n'est JAMAIS stocké
     * - BCrypt ajoute automatiquement un "salt" unique
     * - Le hash est à sens unique (impossible de retrouver le mot de passe)
     * 
     * @param request Les données d'inscription (email, password)
     * @return AuthResponseDto contenant le JWT et l'email
     * @throws IllegalArgumentException Si l'email existe déjà
     */
    @Transactional
    public AuthResponseDto register(RegisterRequestDto request) {
        // 1. VÉRIFICATION : L'email existe-t-il déjà ?
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Un utilisateur avec cet email existe déjà");
        }

        // 2. HASHAGE DU MOT DE PASSE
        // BCrypt génère automatiquement un salt et hashe le mot de passe
        // Exemple : "password123" → "$2a$10$N9qo8uLOickgx2ZMRZoMye..."
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // 3. CRÉATION DE L'UTILISATEUR
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(hashedPassword)  // Stocke le hash, PAS le mot de passe en clair
                .build();

        // 4. SAUVEGARDE EN BASE DE DONNÉES
        User savedUser = userRepository.save(user);

        // 5. GÉNÉRATION DU TOKEN JWT
        // Le token contient l'email de l'utilisateur et expire après 24h
        String jwtToken = jwtService.generateToken(savedUser);

        // 6. CONSTRUCTION DE LA RÉPONSE
        UserDto userDto = UserDto.builder()
                .id(savedUser.getId())
                .username(savedUser.getEmail()) // Utilise l'email comme username
                .email(savedUser.getEmail())
                .createdAt(savedUser.getCreatedAt())
                .build();

        return AuthResponseDto.builder()
                .token(jwtToken)
                .user(userDto)
                .build();
    }

    /**
     * Authentifie un utilisateur existant.
     * 
     * PROCESSUS :
     * 1. Authentifie avec AuthenticationManager (vérifie email + password)
     * 2. Si succès, charge l'utilisateur depuis la BD
     * 3. Génère un nouveau token JWT
     * 4. Retourne le token au client
     * 
     * AUTHENTIFICATION :
     * - AuthenticationManager utilise notre UserDetailsService
     * - Il compare le password fourni avec le hash en base (via BCrypt)
     * - Si invalide, lance une AuthenticationException
     * 
     * @param request Les credentials (email, password)
     * @return AuthResponseDto contenant le JWT et l'email
     * @throws org.springframework.security.core.AuthenticationException Si les credentials sont invalides
     */
    public AuthResponseDto login(LoginRequestDto request) {
        // 1. AUTHENTIFICATION
        // Crée un objet "non authentifié" avec les credentials
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
        );

        // 2. VÉRIFICATION DES CREDENTIALS
        // AuthenticationManager vérifie :
        // - L'utilisateur existe-t-il ? (via UserDetailsService)
        // - Le mot de passe est-il correct ? (via PasswordEncoder.matches())
        // Lance une exception si invalide
        Authentication authentication = authenticationManager.authenticate(authToken);

        // 3. RÉCUPÉRATION DE L'UTILISATEUR AUTHENTIFIÉ
        // À ce stade, on est sûr que les credentials sont valides
        User user = (User) authentication.getPrincipal();

        // 4. GÉNÉRATION D'UN NOUVEAU TOKEN JWT
        String jwtToken = jwtService.generateToken(user);

        // 5. CONSTRUCTION DE LA RÉPONSE
        UserDto userDto = UserDto.builder()
                .id(user.getId())
                .username(user.getEmail()) // Utilise l'email comme username
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .build();

        return AuthResponseDto.builder()
                .token(jwtToken)
                .user(userDto)
                .build();
    }
}
