package com.cbxgroup.notecollab.security;

import com.cbxgroup.notecollab.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service personnalisé pour charger les utilisateurs depuis la base de données.
 * 
 * RÔLE :
 * - Implémente UserDetailsService de Spring Security
 * - Charge un utilisateur par son username (email dans notre cas)
 * - Utilisé par Spring Security pour l'authentification
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Charge un utilisateur par son email.
     * 
     * Cette méthode est appelée automatiquement par Spring Security lors :
     * - De l'authentification (login)
     * - De la validation du JWT (pour charger l'utilisateur associé)
     * 
     * @param username L'email de l'utilisateur (on utilise email comme username)
     * @return UserDetails L'utilisateur trouvé (notre entité User implémente UserDetails)
     * @throws UsernameNotFoundException Si l'utilisateur n'existe pas
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur non trouvé avec l'email : " + username
                ));
    }
}
