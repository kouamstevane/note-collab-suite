-- =====================================================
-- Script de création des tables de partage de notes
-- =====================================================
-- 
-- Ce script crée les tables nécessaires pour :
-- 1. Partager des notes entre utilisateurs (table shares)
-- 2. Générer des liens publics (table public_links)
--
-- Exécution : psql -U postgres -d notes_db -f db-schema-shares.sql
-- =====================================================

-- Table des partages entre utilisateurs
CREATE TABLE IF NOT EXISTS shares (
    id BIGSERIAL PRIMARY KEY,
    note_id BIGINT NOT NULL,
    shared_with_user_id BIGINT NOT NULL,
    permission VARCHAR(20) NOT NULL DEFAULT 'READ',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Clés étrangères
    CONSTRAINT fk_share_note 
        FOREIGN KEY (note_id) 
        REFERENCES notes(id) 
        ON DELETE CASCADE,
    
    CONSTRAINT fk_share_user 
        FOREIGN KEY (shared_with_user_id) 
        REFERENCES users(id) 
        ON DELETE CASCADE,
    
    -- Unicité : une note ne peut être partagée qu'une fois avec le même utilisateur
    CONSTRAINT uk_share_note_user 
        UNIQUE (note_id, shared_with_user_id)
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_shares_note_id ON shares(note_id);
CREATE INDEX IF NOT EXISTS idx_shares_user_id ON shares(shared_with_user_id);

-- Commentaires
COMMENT ON TABLE shares IS 'Partages de notes entre utilisateurs';
COMMENT ON COLUMN shares.permission IS 'Permission accordée : READ ou WRITE';

-- =====================================================

-- Table des liens publics
CREATE TABLE IF NOT EXISTS public_links (
    id BIGSERIAL PRIMARY KEY,
    note_id BIGINT NOT NULL UNIQUE,
    url_token VARCHAR(100) NOT NULL UNIQUE,
    expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Clé étrangère
    CONSTRAINT fk_public_link_note 
        FOREIGN KEY (note_id) 
        REFERENCES notes(id) 
        ON DELETE CASCADE
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_public_links_token ON public_links(url_token);

-- Commentaires
COMMENT ON TABLE public_links IS 'Liens publics pour partager des notes sans authentification';
COMMENT ON COLUMN public_links.url_token IS 'Token UUID unique pour l''URL publique';
COMMENT ON COLUMN public_links.expires_at IS 'Date d''expiration optionnelle du lien';

-- =====================================================
-- Fin du script
-- =====================================================
