# 🔐 Guide de Sécurité - Notes Collab Suite

## Vue d'ensemble

Ce document décrit le système de sécurité mis en place pour protéger l'application et les données utilisateur.

## Architecture de Sécurité

### 1. Authentification JWT (JSON Web Token)

#### Stockage du Token
- **Localisation** : `localStorage` sous la clé `'token'`
- **Format** : `Bearer <token>`
- **Durée de vie** : Définie par le backend (24h par défaut)

#### Flux d'authentification
```
1. Utilisateur se connecte → Backend génère JWT
2. Frontend stocke le token dans localStorage
3. Chaque requête API inclut le token dans le header Authorization
4. Backend valide le token pour chaque requête protégée
```

---

## 2. Protection des Routes (PrivateRoute)

### Localisation
`src/routes/index.tsx`

### Fonctionnement

Le composant `PrivateRoute` implémente une **sécurité multi-niveaux** :

```tsx
const PrivateRoute = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);
  const token = localStorage.getItem('token');
  
  // Double vérification
  const isAuthorized = isAuthenticated && token;
  
  if (!isAuthorized) {
    const logout = useStore.getState().logout;
    logout();
    return <Navigate to="/login" replace />;
  }
  
  return <Outlet />;
};
```

### Vérifications effectuées

1. ✅ **État du store Zustand** : `isAuthenticated === true`
2. ✅ **Présence du token** : `localStorage.getItem('token') !== null`
3. ✅ **Nettoyage automatique** : Si l'une des vérifications échoue, appelle `logout()` et redirige

### Routes protégées

- `/notes` - Liste des notes
- `/notes/:id` - Édition d'une note

---

## 3. Intercepteurs Axios

### Localisation
`src/services/api.ts`

### Intercepteur de Requêtes

**Objectif** : Ajouter automatiquement le token JWT à chaque requête

```typescript
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);
```

**Résultat** : Toutes les requêtes API incluent automatiquement :
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### Intercepteur de Réponses

**Objectif** : Gérer les erreurs d'authentification (401 Unauthorized)

```typescript
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      // Token expiré ou invalide
      const { useStore } = await import('../context/useStore');
      const logout = useStore.getState().logout;
      
      logout(); // Nettoie le store
      window.location.href = '/login'; // Redirige
    }
    return Promise.reject(error);
  }
);
```

**Cas d'utilisation** :
- Token expiré (après 24h)
- Token invalide ou corrompu
- Token supprimé côté serveur

---

## 4. Store Zustand (Gestion d'État)

### Localisation
`src/context/useStore.ts`

### État d'authentification

```typescript
interface AppState {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  // ...
}
```

### Actions d'authentification

#### `login(user, token)`
```typescript
login: (user, token) => {
  localStorage.setItem('token', token);
  set({ 
    user, 
    token, 
    isAuthenticated: true 
  });
}
```

#### `logout()`
```typescript
logout: () => {
  localStorage.removeItem('token');
  set({ 
    user: null, 
    token: null, 
    isAuthenticated: false,
    notes: [],
    selectedNote: null 
  });
}
```

#### `initializeAuth()`
```typescript
initializeAuth: async () => {
  const token = localStorage.getItem('token');
  if (!token) {
    set({ isAuthenticated: false, user: null });
    return;
  }

  try {
    const user = await authService.getCurrentUser();
    set({ user, isAuthenticated: true, token });
  } catch (error) {
    localStorage.removeItem('token');
    set({ user: null, token: null, isAuthenticated: false });
  }
}
```

---

## 5. Flux de Sécurité Complet

### Scénario 1 : Connexion réussie

```
1. Utilisateur entre email/password
2. LoginPage appelle authService.login()
3. Backend valide et retourne { token, user }
4. Frontend appelle store.login(user, token)
5. Token stocké dans localStorage
6. isAuthenticated = true
7. Redirection vers /notes
8. PrivateRoute autorise l'accès
```

### Scénario 2 : Token expiré pendant la navigation

```
1. Utilisateur navigue sur /notes
2. API appelle GET /api/v1/notes
3. Intercepteur ajoute Authorization: Bearer <token>
4. Backend retourne 401 Unauthorized (token expiré)
5. Intercepteur de réponse détecte le 401
6. Appelle logout() → nettoie le store et localStorage
7. Redirige vers /login
8. Utilisateur doit se reconnecter
```

### Scénario 3 : Accès direct à une route protégée sans token

```
1. Utilisateur tape manuellement /notes dans l'URL
2. PrivateRoute vérifie isAuthenticated et token
3. Les deux sont false/null
4. Appelle logout() (nettoyage préventif)
5. Redirige vers /login
6. Accès refusé
```

### Scénario 4 : Suppression manuelle du token (DevTools)

```
1. Utilisateur ouvre DevTools
2. Supprime manuellement localStorage.getItem('token')
3. Tente d'accéder à /notes
4. PrivateRoute détecte token === null
5. Même si isAuthenticated === true (incohérence)
6. Appelle logout() → synchronise l'état
7. Redirige vers /login
```

---

## 6. Bonnes Pratiques Implémentées

### ✅ Sécurité

- **Double vérification** : Store + localStorage
- **Nettoyage automatique** : logout() appelé en cas d'incohérence
- **Gestion des erreurs 401** : Déconnexion automatique
- **Importation dynamique** : Évite les dépendances circulaires

### ✅ Expérience Utilisateur

- **Redirection intelligente** : Vers /login si non authentifié, vers /notes si authentifié
- **Messages clairs** : Toast notifications pour les actions importantes
- **État persistant** : Token conservé entre les sessions (localStorage)

### ✅ Architecture

- **Séparation des responsabilités** :
  - `api.ts` : Gestion des requêtes HTTP
  - `useStore.ts` : Gestion de l'état global
  - `routes/index.tsx` : Protection des routes
  - `auth.service.ts` : Logique d'authentification

---

## 7. Tests de Validation

### Test 1 : Suppression manuelle du token

**Objectif** : Vérifier que PrivateRoute bloque l'accès

**Étapes** :
1. Se connecter normalement
2. Ouvrir DevTools (F12)
3. Console → `localStorage.removeItem('token')`
4. Tenter d'accéder à `/notes`

**Résultat attendu** :
- ✅ Redirection immédiate vers `/login`
- ✅ Store nettoyé (isAuthenticated = false)
- ✅ Accès refusé

### Test 2 : Token expiré

**Objectif** : Vérifier la gestion du 401

**Étapes** :
1. Se connecter normalement
2. Attendre l'expiration du token (ou modifier manuellement)
3. Effectuer une action nécessitant une requête API

**Résultat attendu** :
- ✅ Intercepteur détecte le 401
- ✅ Appelle logout()
- ✅ Redirige vers /login
- ✅ Message d'erreur approprié

### Test 3 : Accès direct sans authentification

**Objectif** : Vérifier la protection des routes

**Étapes** :
1. S'assurer d'être déconnecté
2. Taper manuellement `/notes` dans l'URL

**Résultat attendu** :
- ✅ Redirection immédiate vers `/login`
- ✅ Pas d'accès aux données

---

## 8. Points d'Amélioration Futurs

### 🔄 Refresh Token
- Implémenter un système de refresh token pour renouveler automatiquement les tokens expirés
- Éviter de déconnecter l'utilisateur toutes les 24h

### 🔒 HTTPS Obligatoire
- Forcer HTTPS en production
- Éviter l'interception du token en transit

### 🛡️ Content Security Policy (CSP)
- Ajouter des headers CSP pour prévenir les attaques XSS
- Limiter les sources de scripts autorisées

### 📊 Logging et Monitoring
- Logger les tentatives d'accès non autorisées
- Monitorer les erreurs 401 pour détecter les anomalies

---

## 9. Commandes Utiles pour les Tests

### Vérifier le token stocké
```javascript
// Dans la console DevTools
localStorage.getItem('token')
```

### Supprimer le token manuellement
```javascript
localStorage.removeItem('token')
```

### Vérifier l'état du store
```javascript
// Ajouter temporairement dans le code
console.log(useStore.getState())
```

### Simuler une erreur 401
```javascript
// Modifier temporairement le token
localStorage.setItem('token', 'invalid_token_xyz')
```

---

## 10. Résumé

Le système de sécurité de Notes Collab Suite repose sur **3 piliers** :

1. **🔐 Authentification JWT** : Token sécurisé stocké localement
2. **🛡️ Protection des routes** : PrivateRoute avec double vérification
3. **🔄 Intercepteurs Axios** : Gestion automatique du token et des erreurs

Cette architecture garantit que :
- ✅ Seuls les utilisateurs authentifiés accèdent aux routes protégées
- ✅ Les tokens expirés/invalides déconnectent automatiquement l'utilisateur
- ✅ L'état de l'application reste cohérent (store ↔ localStorage)
- ✅ Les requêtes API incluent toujours le token d'authentification
