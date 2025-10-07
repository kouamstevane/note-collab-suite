package com.cbxgroup.notecollab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuration CORS (Cross-Origin Resource Sharing) pour l'API Spring Boot.
 * 
 * OBJECTIF :
 * Cette configuration permet à l'application React (frontend) tournant sur http://localhost:3000
 * de communiquer avec l'API Spring Boot (backend) tournant sur http://localhost:8080.
 * 
 * POURQUOI CORS EST NÉCESSAIRE ?
 * 
 * Les navigateurs appliquent une politique de sécurité appelée "Same-Origin Policy" (SOP).
 * Elle bloque les requêtes HTTP JavaScript entre des domaines/ports différents.
 * 
 * EXEMPLE DU PROBLÈME SANS CORS :
 * - Frontend React : http://localhost:3000
 * - Backend API    : http://localhost:8080
 * → Le navigateur bloque car les PORTS sont différents (3000 ≠ 8080)
 * 
 * SOLUTION :
 * Le serveur (Spring Boot) doit explicitement autoriser les requêtes cross-origin
 * en envoyant des headers HTTP spéciaux (Access-Control-Allow-Origin, etc.)
 * 
 * CETTE CONFIGURATION :
 * ✅ Autorise http://localhost:3000 (React) à faire des requêtes vers l'API
 * ✅ Accepte toutes les méthodes HTTP : GET, POST, PUT, DELETE, OPTIONS
 * ✅ Autorise les headers d'authentification (Authorization pour JWT)
 * ✅ Permet l'envoi de credentials (cookies, headers d'auth)
 * ✅ S'applique à tous les endpoints (/**)
 * 
 * SÉCURITÉ EN PRODUCTION :
 * ⚠️ En production, remplacez "http://localhost:3000" par votre domaine réel
 *    Exemple : "https://monapp.com"
 * ⚠️ Ne jamais mettre "*" en production (accepterait toutes les origines)
 */
@Configuration
public class CorsConfig {

    /**
     * Configure les règles CORS pour toute l'application.
     * 
     * Cette configuration sera automatiquement appliquée par Spring Security
     * grâce à l'intégration native entre Spring Security et CORS.
     * 
     * @return Source de configuration CORS
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Origine autorisée : React frontend sur localhost:3000
        // En production, remplacer par votre domaine réel (ex: https://monapp.com)
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        
        // Méthodes HTTP autorisées : toutes les méthodes REST standard + OPTIONS (preflight)
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // Headers autorisés dans les requêtes
        // "*" permet tous les headers (incluant Authorization pour JWT, Content-Type, etc.)
        configuration.setAllowedHeaders(List.of("*"));
        
        // Permet l'envoi de credentials (cookies, Authorization headers)
        // Nécessaire pour l'authentification JWT
        configuration.setAllowCredentials(true);
        
        // Headers exposés au client JavaScript
        // Le frontend pourra lire ces headers dans les réponses
        configuration.setExposedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Total-Count"
        ));
        
        // Durée du cache de la réponse preflight (en secondes)
        // Le navigateur ne redemandera pas les permissions CORS pendant cette durée
        configuration.setMaxAge(3600L); // 1 heure
        
        // Applique cette configuration à tous les endpoints (/**)
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
