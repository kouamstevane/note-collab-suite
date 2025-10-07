package com.cbxgroup.notecollab.entity;

/**
 * Énumération définissant les niveaux de visibilité d'une note.
 */
public enum Visibility {
    /**
     * PRIVATE : La note est visible uniquement par son propriétaire.
     */
    PRIVATE,
    
    /**
     * SHARED : La note est partagée avec des utilisateurs spécifiques.
     */
    SHARED,
    
    /**
     * PUBLIC : La note est accessible publiquement via un lien.
     */
    PUBLIC
}

