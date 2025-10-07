package com.cbxgroup.notecollab.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    /**
     * Méthode principale du filtre, appelée pour chaque requête.
     * 
     * @param request La requête HTTP entrante
     * @param response La réponse HTTP sortante
     * @param filterChain La chaîne de filtres à continuer
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        // 1. EXTRACTION DU HEADER AUTHORIZATION
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 2. VÉRIFICATION DU FORMAT DU TOKEN
        // Si pas de header ou ne commence pas par "Bearer ", on passe au filtre suivant
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. EXTRACTION DU TOKEN JWT
        // On retire "Bearer " (7 caractères) pour garder uniquement le token
        jwt = authHeader.substring(7);
        
        // 4. EXTRACTION DU USERNAME (EMAIL) DU TOKEN
        userEmail = jwtService.extractUsername(jwt);

        // 5. VÉRIFICATION ET CHARGEMENT DE L'UTILISATEUR
        // Si on a un email ET que l'utilisateur n'est pas déjà authentifié
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // 6. CHARGEMENT DE L'UTILISATEUR DEPUIS LA BASE DE DONNÉES
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // 7. VALIDATION DU TOKEN
            if (jwtService.isTokenValid(jwt, userDetails)) {
                
                // 8. CRÉATION DE L'OBJET D'AUTHENTIFICATION
                // UsernamePasswordAuthenticationToken représente un utilisateur authentifié
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,           // Principal (l'utilisateur)
                        null,                  // Credentials (mot de passe - on n'en a plus besoin)
                        userDetails.getAuthorities()  // Autorités/Rôles
                );
                
                // 9. AJOUT DE DÉTAILS SUPPLÉMENTAIRES (IP, session, etc.)
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );
                
                // 10. ENREGISTREMENT DANS LE SECURITYCONTEXTHOLDER
                // À partir de maintenant, Spring Security sait que cet utilisateur est authentifié
                // Il sera accessible partout via SecurityContextHolder.getContext().getAuthentication()
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // 11. CONTINUATION DE LA CHAÎNE DE FILTRES
        // Passe la requête au filtre suivant (ou au controller si c'est le dernier filtre)
        filterChain.doFilter(request, response);
    }
}
