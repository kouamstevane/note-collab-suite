package com.cbxgroup.notecollab.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


@Service
public class JwtService {

    /**
     * Clé secrète chargée depuis application.properties
     * Cette valeur DOIT être changée en production !
     */
    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * Durée de validité du token en millisecondes (24h par défaut)
     */
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    /**
     * Extrait le nom d'utilisateur (subject) du token JWT.
     * 
     * @param token Le token JWT
     * @return Le nom d'utilisateur (email)
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extrait une claim spécifique du token JWT.
     * 
     * @param token Le token JWT
     * @param claimsResolver Fonction pour extraire la claim souhaitée
     * @return La valeur de la claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Génère un token JWT pour un utilisateur.
     * 
     * @param userDetails Les détails de l'utilisateur (Spring Security)
     * @return Le token JWT signé
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Génère un token JWT avec des claims supplémentaires.
     * 
     * STRUCTURE D'UN JWT :
     * 
     * Un JWT est composé de 3 parties séparées par des points :
     * HEADER.PAYLOAD.SIGNATURE
     * 
     * 1. HEADER : Métadonnées (algorithme, type)
     *    { "alg": "HS256", "typ": "JWT" }
     * 
     * 2. PAYLOAD : Claims (données utilisateur)
     *    { "sub": "user@example.com", "iat": 1234567890, "exp": 1234654290 }
     * 
     * 3. SIGNATURE : Hash cryptographique
     *    HMACSHA256(base64(header) + "." + base64(payload), secret)
     * 
     * @param extraClaims Claims personnalisées à ajouter
     * @param userDetails Les détails de l'utilisateur
     * @return Le token JWT
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)                          // Claims personnalisées
                .subject(userDetails.getUsername())           // Subject = email de l'utilisateur
                .issuedAt(new Date(System.currentTimeMillis()))  // Date de création
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))  // Date d'expiration
                .signWith(getSignInKey())  // Signature avec HMAC-SHA256
                .compact();  // Génère la chaîne finale
    }

    /**
     * Vérifie si un token est valide pour un utilisateur donné.
     * 
     * VALIDATION EN 2 ÉTAPES :
     * 1. Le username du token correspond à celui de l'utilisateur
     * 2. Le token n'est pas expiré
     * 
     * @param token Le token JWT
     * @param userDetails Les détails de l'utilisateur
     * @return true si le token est valide, false sinon
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Vérifie si un token est expiré.
     * 
     * @param token Le token JWT
     * @return true si expiré, false sinon
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extrait la date d'expiration du token.
     * 
     * @param token Le token JWT
     * @return La date d'expiration
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extrait toutes les claims (données) du token JWT.
     * 
     * Cette méthode PARSE et VÉRIFIE le token :
     * - Décode les 3 parties du JWT
     * - Vérifie la signature avec la clé secrète
     * - Lance une exception si le token est invalide ou expiré
     * 
     * @param token Le token JWT
     * @return Les claims du token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())  // Clé pour vérifier la signature
                .build()
                .parseSignedClaims(token)  // Parse et vérifie
                .getPayload();  // Retourne le payload (claims)
    }

    /**
     * Convertit la clé secrète en format utilisable pour HMAC.
     * 
     * PROCESSUS :
     * 1. La clé est stockée en Base64 dans application.properties
     * 2. On la décode en bytes
     * 3. On la convertit en objet SecretKey pour HMAC-SHA256
     * 
     * @return La clé de signature
     */
    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
