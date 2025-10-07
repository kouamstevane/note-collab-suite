# 🔧 Résolution des Problèmes de Partage

## ❌ Problème : "Erreur lors du partage de la note"

### Solution 1 : Vérifier que les tables existent

```sql
-- Vérifier les tables
SELECT table_name FROM information_schema.tables 
WHERE table_schema = 'public' AND table_name IN ('shares', 'public_links');
```

**Si les tables n'existent pas** :
```bash
psql -U postgres -d notes_db -f backend-spring/src/main/resources/db-schema-shares.sql
```

### Solution 2 : Vérifier que l'utilisateur destinataire existe

```sql
-- Vérifier si l'utilisateur existe
SELECT id, email, full_name FROM users WHERE email = 'bob@test.com';
```

**Si l'utilisateur n'existe pas** :
```sql
-- Créer l'utilisateur (mot de passe : password123)
INSERT INTO users (email, password, full_name, created_at, updated_at)
VALUES (
    'bob@test.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'Bob Test',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);
```

### Solution 3 : Redémarrer le backend

```bash
cd backend-spring
mvn spring-boot:run
```

---

## ❌ Problème : Lien public ne fonctionne pas

### Solution : Vérifier l'URL

✅ **Correct** : `http://localhost:3000/p/abc123-xyz456`  
❌ **Incorrect** : `http://localhost:3000/p/:urlToken`

### Vérifier que le backend a redémarré

Les logs doivent contenir :
```
Mapped "{[GET /api/v1/p/{urlToken}]}" onto ...
```

---

## ❌ Problème : La liste des partages est vide

### Solution : Actualiser la page

1. Rechargez la page (F5)
2. Fermez et rouvrez la note

### Vérifier en base de données

```sql
SELECT 
    s.id,
    n.title as note_title,
    owner.email as owner_email,
    shared.email as shared_with_email,
    s.permission
FROM shares s
JOIN notes n ON s.note_id = n.id
JOIN users owner ON n.owner_id = owner.id
JOIN users shared ON s.shared_with_user_id = shared.id;
```

---

## ❌ Problème : Bob ne voit pas les notes partagées

### Solution 1 : Vérifier le partage en base

```sql
-- Vérifier que le partage existe
SELECT * FROM shares WHERE shared_with_user_id = (
    SELECT id FROM users WHERE email = 'bob@test.com'
);
```

### Solution 2 : Vérifier les logs backend

Cherchez des erreurs lors de l'appel à `/api/v1/notes/shared-with-me`

### Solution 3 : Console navigateur

1. Ouvrez DevTools (F12)
2. Onglet Network
3. Actualisez la page
4. Cherchez la requête `GET /api/v1/notes/shared-with-me`
5. Vérifiez la réponse (devrait contenir un tableau de notes)

---

## 🛠️ Commandes Utiles

### Voir toutes les tables

```sql
SELECT table_name FROM information_schema.tables WHERE table_schema = 'public';
```

### Voir tous les utilisateurs

```sql
SELECT id, email, full_name FROM users;
```

### Voir tous les partages

```sql
SELECT * FROM shares;
```

### Voir tous les liens publics

```sql
SELECT * FROM public_links;
```

### Réinitialiser les partages (⚠️ DANGER)

```sql
-- Supprime TOUS les partages
TRUNCATE TABLE shares CASCADE;
TRUNCATE TABLE public_links CASCADE;
```

---

## 📞 Support

Si le problème persiste :

1. ✅ Vérifiez que le backend est démarré
2. ✅ Vérifiez les logs backend pour les erreurs
3. ✅ Vérifiez la console navigateur (F12)
4. ✅ Exécutez le script SQL de création des tables
5. ✅ Redémarrez le backend

---

## ✅ Checklist de Vérification

- [ ] Backend démarré (`mvn spring-boot:run`)
- [ ] Tables créées (shares, public_links)
- [ ] Utilisateurs test créés
- [ ] Aucune erreur dans les logs backend
- [ ] Aucune erreur dans la console navigateur
