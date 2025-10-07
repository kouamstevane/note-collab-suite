# 📝 Note Collab Suite

Application de Gestion de Notes Collaboratives avec Spring Boot et React.

Spring Boot : https://spring.io/projects/spring-boot
[React] :https://reactjs.org/
[PostgreSQL] : https://www.postgresql.org/
[Docker] : https://www.docker.com/

---

## 🚀 Démarrage Rapide avec Docker

### Prérequis
- Docker Desktop installé et démarré
- Ports disponibles : 5432, 8080, 8081 (prod) ou 3000 (dev)

### Lancer l'application (Mode Production)

```powershell
# 1. Vérifier les prérequis
.\check-requirements.ps1

# 2. Démarrer tous les services
.\start-prod.ps1
```

### Lancer l'application (Mode Développement)

```powershell
# Démarrer avec hot reload
.\start-dev.ps1
```

### Arrêter l'application

```powershell
.\stop.ps1
```


## 📁 Structure du Projet

```
note-collab-suite/
├── backend-spring/          # API REST Spring Boot
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/       # Code source Java
│   │   │   └── resources/  # Configuration
│   │   └── test/           # Tests
│   ├── Dockerfile          # Image Docker du backend
│   └── pom.xml             # Dépendances Maven
│
├── web-frontend/            # Application React
│   ├── src/
│   │   ├── components/     # Composants React
│   │   ├── pages/          # Pages de l'application
│   │   ├── services/       # Services API
│   │   ├── context/        # State management (Zustand)
│   │   ├── hooks/          # Custom React hooks
│   │   ├── lib/            # Utilitaires et helpers
│   │   ├── routes/         # Configuration des routes
│   │   ├── styles/         # Styles CSS globaux
│   │   └── types/          # Définitions TypeScript
│   ├── Dockerfile          # Image Docker du frontend
│   ├── nginx.conf          # Configuration Nginx
│   └── package.json        # Dépendances npm
│
├── docker/
│   └── docker-compose.yml   # Orchestration Docker
├── start-dev.ps1            # Script de démarrage dev
├── start-prod.ps1           # Script de démarrage prod
├── stop.ps1                 # Script d'arrêt
├── check-requirements.ps1   # Vérification des prérequis
```

---

## 🏗️ Architecture

### Stack Technique

**Backend :**
- Java 17
- Spring Boot 3.2.0
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL 16
- Swagger/OpenAPI
- MapStruct

**Frontend :**
- React 19.1.1
- TypeScript
- Vite
- TailwindCSS
- Shadcn/ui
- Zustand (State Management)
- Axios
- React Router
- EasyMDE (Markdown Editor)

**Infrastructure :**
- Docker & Docker Compose
- Nginx (Production)
- PostgreSQL

### Services Docker

| Service | Description | Port |
|---------|-------------|------|
| **db** | PostgreSQL Database | 5432 |
| **api** | Spring Boot API | 8080 |
| **web** | React + Nginx | 8081 (prod) / 3000 (dev) |

---

## 🔑 Fonctionnalités

### Authentification & Sécurité
- ✅ Inscription et connexion avec JWT
- ✅ Protection des routes
- ✅ Gestion des sessions
- ✅ CORS configuré

### Gestion des Notes
- ✅ Créer, éditer, supprimer des notes
- ✅ Éditeur Markdown (EasyMDE)
- ✅ Prévisualisation Markdown
- ✅ 3 niveaux de visibilité : PRIVATE, SHARED, PUBLIC
- ✅ Organisation avec tags
- ✅ Recherche et filtrage (par titre, tag, visibilité)
- ✅ Pagination des résultats

### Collaboration & Partage
- ✅ Partage de notes avec d'autres utilisateurs inscrits
- ✅ Permissions granulaires (READ/WRITE)
- ✅ Génération de liens publics avec token unique
- ✅ Consultation des notes partagées avec vous
- ✅ Révocation des partages et liens publics
- ✅ Affichage des notes publiques sans authentification

---

## 🛠️ Développement

### Sans Docker

#### Backend

```bash
cd backend-spring

# Démarrer PostgreSQL (local ou Docker)
docker run -d -p 5432:5432 -e POSTGRES_DB=notes_db -e POSTGRES_PASSWORD=admin postgres:16-alpine

mvn spring-boot:run # Compiler et lancer l'API

```

#### Frontend

```bash
cd web-frontend

# Installer les dépendances
npm install

# Démarrer en mode dev
npm run dev
```

### Avec Docker (Recommandé)

Voir la section [Démarrage Rapide](#-démarrage-rapide-avec-docker) ci-dessus.

---

## 🧪 Tests

### Backend
```bash
cd backend-spring

# Exécuter tous les tests
mvn test

# Exécuter un test spécifique
mvn test -Dtest=NoteServiceTest
```

### Frontend

```bash
cd web-frontend

# Linter
npm run lint
```

---

## 📖 Documentation

### Documentation Backend
- **[Backend README](./backend-spring/README.md)** - Documentation API
- **[TEST_GUIDE](./backend-spring/TEST_GUIDE.md)** - Guide de tests
- **Swagger UI** : http://localhost:8080/swagger-ui.html

### Documentation API

L'API expose une documentation Swagger interactive :
- **URL** : http://localhost:8080/swagger-ui.html
- **OpenAPI Spec** : http://localhost:8080/api-docs

#### Principaux Endpoints

**Authentification** (`/api/v1/auth`)
- `POST /register` - Créer un compte
- `POST /login` - Se connecter (retourne un JWT)

**Notes** (`/api/v1/notes`) - Requiert authentification
- `GET /` - Lister mes notes (avec pagination, recherche, filtres)
- `POST /` - Créer une note
- `GET /{id}` - Voir une note
- `PUT /{id}` - Modifier une note
- `DELETE /{id}` - Supprimer une note
- `GET /shared-with-me` - Notes partagées avec moi

**Partage** (`/api/v1/notes/{id}`) - Requiert authentification
- `POST /share` - Partager avec un utilisateur (email + permission)
- `DELETE /share` - Révoquer un partage
- `GET /shared-users` - Voir qui a accès
- `POST /public-link` - Générer un lien public
- `DELETE /public-link` - Révoquer le lien public
- `GET /public-link` - Voir le lien public actuel

**Tags** (`/api/v1/tags`) - Requiert authentification
- `GET /` - Lister tous les tags de l'utilisateur

**Notes publiques** (`/api/v1/p`)
- `GET /{token}` - Voir une note publique (sans authentification)

---

## 🔧 Configuration

### Variables d'environnement

#### Backend (`backend-spring/src/main/resources/application.properties`)

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/notes_db
spring.datasource.username=postgres
spring.datasource.password=admin

# JWT
jwt.secret=VotreCleSecreteTresTresLongueEtComplexePourLeJWT2024
jwt.expiration=86400000

# JPA
spring.jpa.hibernate.ddl-auto=update
```

#### Frontend (`web-frontend/.env`)

```env
VITE_API_URL=http://localhost:8080/api
```

#### Docker (`.env` à la racine)

Voir `.env.example` pour un template complet.

---

## 🐳 Commandes Docker Utiles

```bash
# Se placer dans le dossier docker
cd docker

# Démarrer tous les services
docker-compose up -d

# Voir les logs
docker-compose logs -f

# Arrêter
docker-compose down

# Rebuild après modification
docker-compose up -d --build

# Accès à la base de données
docker-compose exec db psql -U postgres -d notes_db

# Status des services
docker-compose ps
```
---

## 🚀 Déploiement en Production

### Avec Docker Compose

```bash
# 1. Cloner le repository
git clone <repo-url>
cd note-collab-suite

# 2. Configurer les variables d'environnement
cp .env.example .env
# Éditer .env avec vos valeurs de production

# 3. Démarrer
docker-compose up -d --build

# 4. Vérifier
docker-compose ps
docker-compose logs -f
```
---
