package com.cbxgroup.notecollab.entity;

/**
 * Énumération définissant les permissions de partage d'une note.
 */
public enum Permission {
    /**
     * READ : L'utilisateur peut uniquement lire la note partagée.
     */
    READ
    
    // Extension future possible :
    // WRITE : Peut modifier la note
    // ADMIN : Peut modifier et partager avec d'autres
}

