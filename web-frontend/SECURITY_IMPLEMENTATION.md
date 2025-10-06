# 🔐 Implémentation de la Sécurité - Résumé Technique

## 📋 Vue d'ensemble

Ce document présente l'implémentation complète du système de sécurité pour Notes Collab Suite.

---

## 1️⃣ Instance Axios Configurée

### 📁 Fichier : `src/services/api.ts`

```typescript
import axios from 'axios';

// URL de base du backend Spring Boot
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

/**
 * Instance Axios configurée pour les appels API
 * 
 * Fonctionnalités :
 * - Ajoute automatiquement le token JWT dans le header Authorization
 * - Gère les erreurs 401 (token expiré/invalide) en déconnectant l'utilisateur
 */
export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * Intercepteur de requêtes
 * Ajoute automatiquement le header Authorization avec le token JWT
 */
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

/**
 * Intercepteur de réponses
 * Gère les erreurs d'authentification (401 Unauthorized)
 * 
 * Note : Utilise une importation dynamique pour éviter les dépendances circulaires
 * avec le store Zustand
 */
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      // Token expiré ou invalide
      // Importation dynamique pour éviter les dépendances circulaires
      const { useStore } = await import('../context/useStore');
      const logout = useStore.getState().logout;
      
      // Déconnexion propre via le store
      logout();
      
      // Redirection vers la page de connexion
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
```

### ✅ Points clés de l'intercepteur

| Aspect | Implémentation |
|--------|----------------|
| **Ajout du token** | Automatique via `interceptors.request` |
| **Format du header** | `Authorization: Bearer <token>` |
| **Gestion 401** | Déconnexion automatique + redirection |
| **Éviter les cycles** | Importation dynamique du store |
| **Nettoyage** | Appelle `logout()` pour synchroniser l'état |

---

## 2️⃣ Composant ProtectedRoute

### 📁 Fichier : `src/routes/index.tsx`

```typescript
import { createBrowserRouter, Navigate, Outlet } from 'react-router-dom';
import { useStore } from '../context/useStore';

// Layout
import MainLayout from '../components/layout/MainLayout.tsx';

// Pages publiques (sans layout)
import HomePage from '../pages/HomePage.tsx';
import LoginPage from '../pages/LoginPage.tsx';
import RegisterPage from '../pages/RegisterPage.tsx';
import PublicNoteViewPage from '../pages/PublicNoteViewPage.tsx';

// Pages privées (avec layout)
import NotesListPage from '../pages/NotesListPage.tsx';
import NoteEditPage from '../pages/NoteEditPage.tsx';

/**
 * PrivateRoute - Protège les routes qui nécessitent une authentification
 * 
 * Sécurité multi-niveaux :
 * 1. Vérifie l'état isAuthenticated du store Zustand
 * 2. Vérifie la présence du token dans localStorage
 * 3. Si l'une des vérifications échoue, redirige vers /login
 * 
 * Utilise Outlet pour permettre les routes imbriquées
 */
const PrivateRoute = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);
  const token = localStorage.getItem('token');
  
  // Double vérification : état du store ET présence du token
  const isAuthorized = isAuthenticated && token;
  
  if (!isAuthorized) {
    // Si pas authentifié, nettoyer le store et rediriger
    const logout = useStore.getState().logout;
    logout();
    return <Navigate to="/login" replace />;
  }
  
  return <Outlet />;
};

/**
 * PublicRoute - Redirige les utilisateurs connectés vers /notes
 * Utilise Outlet pour permettre les routes imbriquées
 */
const PublicRoute = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);
  
  return !isAuthenticated ? <Outlet /> : <Navigate to="/notes" replace />;
};

/**
 * Configuration du router avec routes imbriquées (nested routes)
 */
export const router = createBrowserRouter([
  // ===== ROUTES PUBLIQUES (sans layout) =====
  {
    path: '/',
    element: <HomePage />,
  },
  {
    element: <PublicRoute />,
    children: [
      {
        path: '/login',
        element: <LoginPage />,
      },
      {
        path: '/register',
        element: <RegisterPage />,
      },
    ],
  },
  {
    path: '/p/:url_token',
    element: <PublicNoteViewPage />,
  },

  // ===== ROUTES PRIVÉES (avec MainLayout) =====
  {
    element: <PrivateRoute />, // Protection auth
    children: [
      {
        element: <MainLayout />, // Layout parent avec Header + Outlet
        children: [
          {
            path: '/notes',
            element: <NotesListPage />,
          },
          {
            path: '/notes/:id',
            element: <NoteEditPage />,
          },
        ],
      },
    ],
  },

  // ===== ROUTE 404 =====
  {
    path: '*',
    element: <Navigate to="/" replace />,
  },
]);

export default router;
```

### ✅ Points clés du ProtectedRoute

| Vérification | Description |
|--------------|-------------|
| **1. Store Zustand** | `isAuthenticated === true` |
| **2. localStorage** | `token !== null` |
| **3. Double check** | `isAuthenticated && token` |
| **4. Nettoyage** | Appelle `logout()` si échec |
| **5. Redirection** | Vers `/login` si non autorisé |

---

## 3️⃣ Routes Protégées

### Routes privées (nécessitent authentification)

```
✅ /notes          → Liste des notes
✅ /notes/:id      → Édition d'une note
```

### Routes publiques (accessibles sans authentification)

```
✅ /               → Page d'accueil
✅ /login          → Connexion
✅ /register       → Inscription
✅ /p/:url_token   → Vue publique d'une note partagée
```

---

## 4️⃣ Flux de Sécurité Complet

### Diagramme de flux

```
┌─────────────────────────────────────────────────────────────┐
│                    UTILISATEUR NON CONNECTÉ                  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │  Tente d'accéder │
                    │    à /notes      │
                    └─────────────────┘
                              │
                              ▼
                    ┌─────────────────────┐
                    │   PrivateRoute      │
                    │   vérifie :         │
                    │   - isAuthenticated │
                    │   - token présent   │
                    └─────────────────────┘
                              │
                    ┌─────────┴─────────┐
                    │                   │
                    ▼                   ▼
            ┌──────────────┐    ┌──────────────┐
            │   ❌ ÉCHEC   │    │   ✅ SUCCÈS  │
            │              │    │              │
            │ logout()     │    │ Affiche      │
            │ Redirige     │    │ /notes       │
            │ vers /login  │    │              │
            └──────────────┘    └──────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    REQUÊTE API AVEC TOKEN                    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────────┐
                    │  Intercepteur       │
                    │  de requêtes        │
                    │  Ajoute :           │
                    │  Authorization:     │
                    │  Bearer <token>     │
                    └─────────────────────┘
                              │
                              ▼
                    ┌─────────────────────┐
                    │   Backend Spring    │
                    │   Valide le token   │
                    └─────────────────────┘
                              │
                    ┌─────────┴─────────┐
                    │                   │
                    ▼                   ▼
            ┌──────────────┐    ┌──────────────┐
            │  401 Error   │    │  200 OK      │
            │              │    │              │
            │ Intercepteur │    │ Données      │
            │ détecte 401  │    │ retournées   │
            │              │    │              │
            │ logout()     │    │              │
            │ Redirige     │    │              │
            │ vers /login  │    │              │
            └──────────────┘    └──────────────┘
```

---

## 5️⃣ Validation - Test Manuel

### 🧪 Test de suppression du token

**Commandes à exécuter dans la console DevTools :**

```javascript
// 1. Vérifier le token actuel
localStorage.getItem('token')
// Résultat : "eyJhbGciOiJIUzI1NiJ9..."

// 2. Supprimer le token
localStorage.removeItem('token')

// 3. Vérifier la suppression
localStorage.getItem('token')
// Résultat : null

// 4. Tenter d'accéder à /notes
// → Redirection automatique vers /login ✅
```

### 🧪 Test de token invalide

```javascript
// 1. Modifier le token pour le rendre invalide
localStorage.setItem('token', 'invalid_token_xyz')

// 2. Effectuer une action qui déclenche une requête API
// (ex: charger les notes, créer une note)

// 3. Observer le comportement :
// - Backend retourne 401 ✅
// - Intercepteur détecte l'erreur ✅
// - logout() est appelé ✅
// - Redirection vers /login ✅
```

### 🧪 Vérification dans Network DevTools

1. Ouvrir DevTools (F12)
2. Onglet **Network**
3. Effectuer une requête API
4. Cliquer sur la requête
5. Vérifier dans **Headers** → **Request Headers** :

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QHRlc3QuY29tIiwiaWF0IjoxNzU...
```

✅ **Le token est automatiquement ajouté par l'intercepteur**

---

## 6️⃣ Checklist de Validation Finale

### ✅ Intercepteur API

- [x] Instance Axios créée avec baseURL configurée
- [x] Intercepteur de requêtes ajoute `Authorization: Bearer <token>`
- [x] Token récupéré depuis `localStorage.getItem('token')`
- [x] Intercepteur de réponses gère les erreurs 401
- [x] Erreur 401 → appelle `logout()` du store
- [x] Erreur 401 → redirige vers `/login`
- [x] Utilise importation dynamique pour éviter les cycles

### ✅ ProtectedRoute

- [x] Vérifie `isAuthenticated` du store Zustand
- [x] Vérifie présence du token dans localStorage
- [x] Double vérification : `isAuthenticated && token`
- [x] Appelle `logout()` si non autorisé
- [x] Redirige vers `/login` si échec
- [x] Utilise `<Outlet />` pour routes imbriquées

### ✅ Application aux Routes

- [x] `/notes` protégée par `PrivateRoute`
- [x] `/notes/:id` protégée par `PrivateRoute`
- [x] Routes publiques accessibles sans auth
- [x] Routes privées inaccessibles sans token valide

### ✅ Tests de Validation

- [x] Suppression manuelle du token → Accès bloqué
- [x] Token invalide → Erreur 401 gérée
- [x] Accès direct sans auth → Redirection
- [x] Token ajouté automatiquement aux requêtes
- [x] Vérification dans Network DevTools

---

## 7️⃣ Code de l'Intercepteur (Complet)

### Version finale avec logs de débogage (optionnel)

```typescript
import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Intercepteur de requêtes
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    
    // Log de débogage (à retirer en production)
    console.log('🚀 API Request:', {
      url: config.url,
      method: config.method,
      hasToken: !!token
    });
    
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    console.error('❌ Request Error:', error);
    return Promise.reject(error);
  }
);

// Intercepteur de réponses
api.interceptors.response.use(
  (response) => {
    // Log de débogage (à retirer en production)
    console.log('✅ API Response:', {
      url: response.config.url,
      status: response.status
    });
    return response;
  },
  async (error) => {
    console.error('❌ API Error:', {
      url: error.config?.url,
      status: error.response?.status,
      message: error.message
    });
    
    if (error.response?.status === 401) {
      console.warn('🔒 401 Unauthorized - Logging out...');
      
      const { useStore } = await import('../context/useStore');
      const logout = useStore.getState().logout;
      
      logout();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
```

---

## 8️⃣ Résumé des Bonnes Pratiques Implémentées

### 🔐 Sécurité

1. **Double vérification** : Store Zustand + localStorage
2. **Nettoyage automatique** : `logout()` appelé en cas d'incohérence
3. **Gestion des erreurs 401** : Déconnexion automatique
4. **Importation dynamique** : Évite les dépendances circulaires
5. **Token JWT** : Stocké de manière sécurisée dans localStorage

### 🎯 Architecture

1. **Séparation des responsabilités** :
   - `api.ts` → Gestion HTTP
   - `useStore.ts` → État global
   - `routes/index.tsx` → Protection des routes
   - `auth.service.ts` → Logique métier

2. **Routes imbriquées** : Utilisation de `<Outlet />` pour une structure claire

3. **Intercepteurs Axios** : Centralisation de la logique d'authentification

### 📊 Expérience Utilisateur

1. **Redirection intelligente** : Vers `/login` si non auth, vers `/notes` si auth
2. **Messages clairs** : Toast notifications pour les actions
3. **Persistance** : Token conservé entre les sessions

---

## 9️⃣ Prochaines Étapes (Optionnel)

### 🔄 Améliorations futures

1. **Refresh Token** : Renouveler automatiquement les tokens expirés
2. **HTTPS** : Forcer HTTPS en production
3. **CSP Headers** : Content Security Policy pour prévenir XSS
4. **Rate Limiting** : Limiter les tentatives de connexion
5. **2FA** : Authentification à deux facteurs

---

## ✅ Validation Finale

Le système de sécurité est **complet et fonctionnel** si :

1. ✅ Le token est automatiquement ajouté à chaque requête API
2. ✅ Les erreurs 401 déconnectent l'utilisateur et redirigent vers /login
3. ✅ Les routes privées sont inaccessibles sans token valide
4. ✅ La suppression manuelle du token bloque l'accès
5. ✅ L'état du store reste synchronisé avec localStorage

**Tous les objectifs de sécurité sont atteints ! 🎉**
