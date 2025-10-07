package com.cbxgroup.notecollab.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Configuration de la sécurité Spring Security.
 * 
 * RÔLE DU SECURITYFILTERCHAIN :
 * 
 * Le SecurityFilterChain est le CŒUR de la sécurité dans Spring Security.
 * Il définit une CHAÎNE DE FILTRES qui interceptent chaque requête HTTP.
 * 
 * FONCTIONNEMENT :
 * 1. Chaque requête passe par cette chaîne de filtres
 * 2. Chaque filtre peut :
 *    - Authentifier l'utilisateur
 *    - Vérifier les autorisations
 *    - Bloquer la requête
 *    - La laisser passer au filtre suivant
 * 3. Si tous les filtres valident, la requête atteint le controller
 * 
 * CONFIGURATION STATELESS (SANS SESSION) :
 * 
 * On configure Spring Security en mode STATELESS car :
 * - Les API REST ne doivent pas maintenir d'état côté serveur
 * - Chaque requête doit être autonome (contenir toutes les infos nécessaires)
 * - On utilise JWT pour transporter l'authentification dans chaque requête
 * - Pas de cookies de session, pas de stockage côté serveur
 * 
 * AVANTAGES :
 * - Scalabilité horizontale (plusieurs serveurs sans partage de session)
 * - Simplicité (pas de gestion de session côté serveur)
 * - Compatibilité mobile/SPA (pas de cookies)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;
    private final CorsConfigurationSource corsConfigurationSource;

    /**
     * Configure la chaîne de filtres de sécurité.
     * 
     * DÉSACTIVATION DU CSRF (Cross-Site Request Forgery) :
     * 
     * POURQUOI C'EST ACCEPTABLE POUR UNE API REST ?
     * 
     * 1. LE CSRF PROTÈGE CONTRE :
     *    - Les attaques où un site malveillant force l'exécution d'actions
     *    - UNIQUEMENT si l'authentification est basée sur des COOKIES de session
     * 
     * 2. NOTRE API N'UTILISE PAS DE COOKIES :
     *    - Authentification par JWT dans le header Authorization
     *    - Les tokens JWT ne sont pas envoyés automatiquement par le navigateur
     *    - Un site malveillant ne peut pas accéder au JWT stocké (localStorage/sessionStorage)
     * 
     * 3. QUAND LE CSRF EST NÉCESSAIRE :
     *    - Applications web traditionnelles avec sessions cookies
     *    - Authentification basée sur cookies
     * 
     * 4. NOTRE APPROCHE (STATELESS + JWT) :
     *    - Pas de cookies = pas de CSRF possible
     *    - Le client doit explicitement envoyer le JWT
     *    - Un site malveillant ne peut pas forcer l'envoi du JWT
     * 
     * CONCLUSION : Désactiver CSRF est SÉCURISÉ pour une API REST stateless.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Désactive CSRF (sécurisé pour API REST stateless)
                .csrf(AbstractHttpConfigurer::disable)
                
                // Active CORS avec la configuration définie dans CorsConfig
                // Permet à React (localhost:3000) de communiquer avec l'API (localhost:8080)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                
                // Configuration des autorisations
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics (pas d'authentification requise)
                        .requestMatchers(
                                "/api/v1/auth/**",           // Inscription, connexion
                                "/api/v1/p/**",              // Accès public aux notes
                                "/swagger-ui/**",            // Documentation Swagger
                                "/v3/api-docs/**",           // OpenAPI
                                "/swagger-ui.html",
                                "/api-docs/**"
                        ).permitAll()
                        
                        // Tous les autres endpoints nécessitent une authentification
                        .anyRequest().authenticated()
                )
                
                // Configuration de la gestion de session : STATELESS
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                
                // Configuration du provider d'authentification
                .authenticationProvider(authenticationProvider())
                
                // Ajoute notre filtre JWT AVANT le filtre d'authentification par username/password
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Provider d'authentification utilisant notre UserDetailsService.
     * 
     * RÔLE :
     * - Charge l'utilisateur depuis la base de données via UserDetailsService
     * - Vérifie le mot de passe avec le PasswordEncoder
     * - Retourne un objet Authentication si les credentials sont valides
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Manager d'authentification utilisé pour authentifier manuellement.
     * Nécessaire pour le endpoint de login.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Encodeur de mot de passe utilisant BCrypt.
     * 
     * BCRYPT :
     * - Algorithme de hashage conçu pour les mots de passe
     * - Inclut un "salt" automatique (protection contre les rainbow tables)
     * - Coût configurable (nombre d'itérations)
     * - Standard de l'industrie pour stocker des mots de passe
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
