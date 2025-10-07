# ⚡ Guide de Test Rapide - Système de Partage

## 🎯 Objectif

Tester rapidement que toutes les fonctionnalités de partage fonctionnent correctement.

---

## ⚙️ Prérequis (5 minutes)

### 1. **Base de données**

Exécutez ce script SQL une seule fois :

```sql
-- Tables de partage
CREATE TABLE IF NOT EXISTS shares (
    id BIGSERIAL PRIMARY KEY,
    note_id BIGINT NOT NULL,
    shared_with_user_id BIGINT NOT NULL,
    permission VARCHAR(20) NOT NULL DEFAULT 'READ',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_share_note FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE,
    CONSTRAINT fk_share_user FOREIGN KEY (shared_with_user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_share_note_user UNIQUE (note_id, shared_with_user_id)
);

CREATE TABLE IF NOT EXISTS public_links (
    id BIGSERIAL PRIMARY KEY,
    note_id BIGINT NOT NULL UNIQUE,
    url_token VARCHAR(100) NOT NULL UNIQUE,
    expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_public_link_note FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE
);

-- Utilisateurs test (mot de passe : password123)
INSERT INTO users (email, password, full_name, created_at, updated_at)
VALUES 
    ('alice@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alice', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('bob@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Bob', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (email) DO NOTHING;
```

### 2. **Redémarrer le backend**

```bash
cd backend-spring
mvn spring-boot:run
```

⏳ Attendez le message : `Started NoteCollabSuiteApplication`

---

## 🧪 Tests (10 minutes)

### ✅ **Test 1 : Partage avec Utilisateur** (2 min)

1. Connectez-vous : `alice@test.com` / `password123`
2. Créez une note : "Test Partage"
3. Scrollez jusqu'à "Partage de la note"
4. Email : `bob@test.com`
5. Cliquez sur le bouton de partage
6. ✅ **Succès** : "Note partagée avec bob@test.com"
7. ✅ **Vérification** : Bob apparaît dans la liste "Partagée avec (1)"

### ✅ **Test 2 : Voir Note Partagée** (1 min)

1. **Déconnectez-vous** (menu → Déconnexion)
2. Connectez-vous : `bob@test.com` / `password123`
3. ✅ **Succès** : Section "Notes partagées avec moi (1)" en haut
4. ✅ **Vérification** : La note "Test Partage" est visible
5. Cliquez dessus → ✅ Contenu accessible

### ✅ **Test 3 : Lien Public** (2 min)

1. **Déconnectez-vous**
2. Connectez-vous : `alice@test.com`
3. Ouvrez la note "Test Partage"
4. Scrollez jusqu'à "Lien public"
5. Cliquez sur "Générer un lien public"
6. ✅ **Succès** : URL affichée `http://localhost:3000/p/...`
7. **Copiez l'URL** (bouton copier)

### ✅ **Test 4 : Accès Public** (1 min)

1. **Ouvrez un navigateur privé** (Ctrl+Shift+N)
2. Collez l'URL copiée
3. ✅ **Succès** : La note s'affiche **sans connexion**
4. ✅ **Vérification** : 
   - Titre visible
   - Contenu visible
   - "Partagée par alice@test.com"

### ✅ **Test 5 : Révocation Partage** (2 min)

1. Connectez-vous : `alice@test.com`
2. Ouvrez la note "Test Partage"
3. Dans la liste "Partagée avec (1)"
4. Cliquez sur l'icône 🗑️ à côté de bob@test.com
5. ✅ **Succès** : "Partage révoqué avec bob@test.com"
6. ✅ **Vérification** : Bob disparaît de la liste

**Vérification côté Bob** :
7. **Déconnectez-vous**
8. Connectez-vous : `bob@test.com`
9. ✅ **Succès** : "Notes partagées avec moi (0)"
10. La note n'est plus visible

### ✅ **Test 6 : Révocation Lien Public** (1 min)

1. Connectez-vous : `alice@test.com`
2. Ouvrez la note "Test Partage"
3. Cliquez sur l'icône 🗑️ à côté du lien public
4. ✅ **Succès** : "Lien public révoqué"
5. ✅ **Vérification** : Le lien disparaît

**Vérification accès public** :
6. **Ouvrez un navigateur privé**
7. Collez l'ancien lien public
8. ✅ **Succès** : Erreur "Note non trouvée ou lien expiré"

---

## 📊 Résultat Attendu

Si **tous les tests ✅** passent :

```
┌─────────────────────────────────────────────┐
│  🎉 SYSTÈME 100% FONCTIONNEL 🎉           │
├─────────────────────────────────────────────┤
│ ✅ Partage utilisateur                      │
│ ✅ Notes partagées visibles                 │
│ ✅ Lien public accessible                   │
│ ✅ Révocation partage                       │
│ ✅ Révocation lien                          │
│ ✅ Persistance des données                  │
│ ✅ Liste des partages                       │
└─────────────────────────────────────────────┘
```

---

## ❌ Dépannage Express

### **Problème : "Utilisateur non trouvé"**
```bash
# Vérifier les utilisateurs
psql -U postgres -d notes_db -c "SELECT email FROM users;"
```

### **Problème : Lien public ne fonctionne pas**
1. Vérifiez que le backend est bien redémarré
2. Vérifiez l'URL : doit être `/p/...` (pas `/p/:urlToken`)
3. Console navigateur (F12) → cherchez les erreurs

### **Problème : Tables manquantes**
```bash
# Exécuter le script de création
psql -U postgres -d notes_db -f backend-spring/src/main/resources/db-schema-shares.sql
```

---

## 📝 Checklist Finale

Avant de valider :

- [ ] Backend redémarré
- [ ] Tables créées
- [ ] 2 utilisateurs test créés
- [ ] Test 1 ✅ (Partage)
- [ ] Test 2 ✅ (Voir partage)
- [ ] Test 3 ✅ (Lien public)
- [ ] Test 4 ✅ (Accès public)
- [ ] Test 5 ✅ (Révocation partage)
- [ ] Test 6 ✅ (Révocation lien)

---

**Durée totale** : ~15 minutes (5 min setup + 10 min tests)

**Tous les tests passent ?** 🎉 **Le système est prêt !**
