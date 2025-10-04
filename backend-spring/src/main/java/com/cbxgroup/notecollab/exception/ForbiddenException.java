package com.cbxgroup.notecollab.exception;

/**
 * Exception lancée quand un utilisateur tente d'accéder à une ressource
 * qui ne lui appartient pas.
 * 
 * STATUT HTTP : 403 Forbidden
 * 
 * DIFFÉRENCE AVEC 401 Unauthorized :
 * - 401 : Vous n'êtes pas authentifié (pas de token ou token invalide)
 * - 403 : Vous êtes authentifié mais n'avez pas le droit d'accéder à cette ressource
 * 
 * EXEMPLE :
 * User A tente d'accéder à une note appartenant à User B
 * → 403 Forbidden : "Vous n'êtes pas autorisé à accéder à cette note"
 */
public class ForbiddenException extends RuntimeException {
    
    public ForbiddenException(String message) {
        super(message);
    }
}

