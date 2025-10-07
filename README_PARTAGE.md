# 📚 Système de Partage de Notes - Documentation

## 🎯 Vue d'ensemble

Le système permet de :
1. **Partager des notes avec d'autres utilisateurs** par email
2. **Générer des liens publics** accessibles sans authentification
3. **Gérer les partages** (voir la liste, révoquer)
4. **Consulter les notes partagées** avec soi

---

## ✨ Fonctionnalités

### 1. Partage Utilisateur
- Partager une note avec n'importe quel utilisateur enregistré
- Permissions : READ (lecture seule) ou WRITE (modification)
- Notification au destinataire dans "Notes partagées avec moi"

### 2. Lien Public
- Générer un lien unique pour partager publiquement
- Accès sans authentification
- Révocation à tout moment

### 3. Gestion des Partages
- Liste complète des utilisateurs avec qui la note est partagée
- Révocation individuelle des partages
- Persistance automatique

### 4. Notes Partagées
- Section dédiée "Notes partagées avec moi"
- Affichage de l'email du propriétaire
- Design distinctif (fond bleu clair)

---

## 🏗️ Architecture

### Backend (Spring Boot)

```
entity/
├── Share.java              # Entité de partage utilisateur
└── PublicLink.java         # Entité de lien public

repository/
├── ShareRepository.java    # CRUD partages
└── PublicLinkRepository.java # CRUD liens publics

service/
└── NoteService.java        # Logique métier

controller/
├── NoteController.java     # API privée (authentifiée)
└── PublicNoteController.java # API publique
```

### Frontend (React)

```
services/
└── notes.service.ts        # Appels API

pages/
├── NoteEditPage.tsx        # Gestion des partages
├── NotesListPage.tsx       # Liste + notes partagées
└── PublicNoteViewPage.tsx  # Vue publique

routes/
└── index.tsx               # Configuration routes
```

---

## 🔌 API Endpoints

### Endpoints Authentifiés

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| **POST** | `/api/v1/notes/{id}/share` | Partager avec un utilisateur |
| **DELETE** | `/api/v1/notes/{id}/share` | Révoquer un partage |
| **GET** | `/api/v1/notes/{id}/shared-users` | Liste des utilisateurs partagés |
| **POST** | `/api/v1/notes/{id}/public-link` | Générer un lien public |
| **GET** | `/api/v1/notes/{id}/public-link` | Récupérer le lien public |
| **DELETE** | `/api/v1/notes/{id}/public-link` | Révoquer le lien public |
| **GET** | `/api/v1/notes/shared-with-me` | Notes partagées avec moi |

### Endpoints Publics

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| **GET** | `/api/v1/p/{urlToken}` | Accéder à une note publique |

---

## 📊 Modèle de Données

### Table `shares`

| Colonne | Type | Description |
|---------|------|-------------|
| `id` | BIGSERIAL | ID unique |
| `note_id` | BIGINT | ID de la note |
| `shared_with_user_id` | BIGINT | ID de l'utilisateur destinataire |
| `permission` | VARCHAR(20) | READ ou WRITE |
| `created_at` | TIMESTAMP | Date de création |

### Table `public_links`

| Colonne | Type | Description |
|---------|------|-------------|
| `id` | BIGSERIAL | ID unique |
| `note_id` | BIGINT | ID de la note (UNIQUE) |
| `url_token` | VARCHAR(100) | Token UUID (UNIQUE) |
| `expires_at` | TIMESTAMP | Date d'expiration (nullable) |
| `created_at` | TIMESTAMP | Date de création |

---

## 📦 Installation

### 1. Base de Données

```bash
psql -U postgres -d notes_db -f backend-spring/src/main/resources/db-schema-shares.sql
```

### 2. Backend

```bash
cd backend-spring
mvn clean install
mvn spring-boot:run
```

### 3. Frontend

```bash
cd web-frontend
npm install
npm run dev
```

---

## 🧪 Tests

Suivez le guide : **`GUIDE_TEST_RAPIDE.md`**

Temps : ~15 minutes

---

## 📚 Documentation

| Document | Description |
|----------|-------------|
| `GUIDE_TEST_RAPIDE.md` | Guide de test en 15 minutes |
| `TROUBLESHOOTING_PARTAGE.md` | Résolution de problèmes |

---

## 🔒 Sécurité

- ✅ Vérification ownership (seul le propriétaire peut partager/révoquer)
- ✅ Authentification JWT sur tous les endpoints privés
- ✅ Endpoints publics isolés dans `/api/v1/p/**`
- ✅ Protection CSRF désactivée (API stateless)

---

## ✅ Statut

**Production Ready !**

Le système de partage est entièrement fonctionnel et testé.

---

## 🐛 Problèmes ?

Consultez **`TROUBLESHOOTING_PARTAGE.md`** pour les solutions.
