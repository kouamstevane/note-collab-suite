package com.cbxgroup.notecollab.exception;

/**
 * Exception lancée quand une ressource demandée n'existe pas.
 * 
 * STATUT HTTP : 404 Not Found
 * 
 * EXEMPLES :
 * - Note avec ID 999 n'existe pas
 * - Tag avec label "inexistant" n'existe pas
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

