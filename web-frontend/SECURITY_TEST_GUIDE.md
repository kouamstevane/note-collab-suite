# 🧪 Guide de Test - Sécurité

## Objectif
Valider que le système de sécurité fonctionne correctement en testant tous les scénarios de protection.

---

## ✅ Test 1 : Suppression Manuelle du Token

### Objectif
Vérifier que `PrivateRoute` bloque l'accès quand le token est supprimé manuellement.

### Étapes à suivre

1. **Connexion normale**
   - Ouvrir l'application : `http://localhost:3000`
   - Se connecter avec des identifiants valides
   - Vérifier que vous êtes redirigé vers `/notes`

2. **Vérifier le token**
   - Ouvrir DevTools (F12)
   - Aller dans l'onglet **Console**
   - Taper : 
   ```javascript
   localStorage.getItem('token')
   ```
   - ✅ **Résultat attendu** : Un token JWT s'affiche (ex: `eyJhbGciOiJIUzI1NiJ9...`)

3. **Supprimer le token**
   - Dans la console, taper :
   ```javascript
   localStorage.removeItem('token')
   ```
   - ✅ **Résultat attendu** : `undefined`

4. **Tenter d'accéder à une route protégée**
   - Dans l'URL, taper manuellement : `http://localhost:3000/notes`
   - Appuyer sur Entrée

5. **Vérification finale**
   - ✅ **Résultat attendu** :
     - Redirection immédiate vers `/login`
     - Impossible d'accéder à `/notes`
     - Le store est nettoyé (vérifier avec `useStore.getState()` si ajouté temporairement)

### Code de vérification (optionnel)

Ajouter temporairement dans `PrivateRoute` pour déboguer :

```tsx
const PrivateRoute = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);
  const token = localStorage.getItem('token');
  
  console.log('🔐 PrivateRoute Check:', { isAuthenticated, hasToken: !!token });
  
  const isAuthorized = isAuthenticated && token;
  
  if (!isAuthorized) {
    console.log('❌ Access Denied - Redirecting to /login');
    const logout = useStore.getState().logout;
    logout();
    return <Navigate to="/login" replace />;
  }
  
  console.log('✅ Access Granted');
  return <Outlet />;
};
```

---

## ✅ Test 2 : Token Invalide (Erreur 401)

### Objectif
Vérifier que l'intercepteur Axios gère correctement les erreurs 401.

### Étapes à suivre

1. **Connexion normale**
   - Se connecter à l'application
   - Accéder à `/notes`

2. **Modifier le token pour le rendre invalide**
   - Ouvrir DevTools (F12) → Console
   - Taper :
   ```javascript
   localStorage.setItem('token', 'invalid_token_xyz123')
   ```

3. **Effectuer une action nécessitant une requête API**
   - Cliquer sur "Nouvelle Note" ou rafraîchir la page
   - L'application va tenter de charger les notes avec le token invalide

4. **Vérification finale**
   - ✅ **Résultat attendu** :
     - Le backend retourne 401 Unauthorized
     - L'intercepteur détecte l'erreur
     - Appelle `logout()` automatiquement
     - Redirige vers `/login`
     - Message d'erreur affiché (optionnel)

### Vérifier dans la console réseau (Network)

1. Ouvrir DevTools → Onglet **Network**
2. Effectuer l'action qui déclenche une requête API
3. Chercher la requête qui a échoué
4. Vérifier :
   - **Status** : `401 Unauthorized`
   - **Headers** → Request Headers → `Authorization: Bearer invalid_token_xyz123`

---

## ✅ Test 3 : Accès Direct Sans Authentification

### Objectif
Vérifier que les routes protégées sont inaccessibles sans authentification.

### Étapes à suivre

1. **S'assurer d'être déconnecté**
   - Si connecté, cliquer sur "Déconnexion"
   - OU supprimer le token : `localStorage.removeItem('token')`

2. **Tenter d'accéder directement à une route protégée**
   - Dans l'URL, taper : `http://localhost:3000/notes`
   - Appuyer sur Entrée

3. **Vérification finale**
   - ✅ **Résultat attendu** :
     - Redirection immédiate vers `/login`
     - Aucune donnée chargée
     - Aucun appel API effectué

4. **Tester avec une autre route protégée**
   - Taper : `http://localhost:3000/notes/123`
   - ✅ **Résultat attendu** : Même comportement (redirection vers `/login`)

---

## ✅ Test 4 : Persistance de Session

### Objectif
Vérifier que le token persiste entre les sessions (rechargement de page).

### Étapes à suivre

1. **Connexion normale**
   - Se connecter à l'application
   - Accéder à `/notes`

2. **Vérifier le token**
   - Console : `localStorage.getItem('token')`
   - ✅ Token présent

3. **Rafraîchir la page**
   - Appuyer sur F5 ou Ctrl+R
   - OU fermer et rouvrir l'onglet

4. **Vérification finale**
   - ✅ **Résultat attendu** :
     - Toujours connecté (pas de redirection vers `/login`)
     - Les notes s'affichent correctement
     - Le header affiche le nom d'utilisateur

### Vérifier le flux d'initialisation

Le composant `AuthProvider` doit appeler `initializeAuth()` au démarrage :

```tsx
useEffect(() => {
  initializeAuth();
}, [initializeAuth]);
```

---

## ✅ Test 5 : Intercepteur de Requêtes

### Objectif
Vérifier que le token est automatiquement ajouté à chaque requête API.

### Étapes à suivre

1. **Connexion normale**
   - Se connecter à l'application

2. **Ouvrir DevTools → Network**
   - Activer l'enregistrement des requêtes

3. **Effectuer une action qui déclenche une requête API**
   - Exemple : Charger les notes, créer une note, etc.

4. **Inspecter la requête**
   - Cliquer sur la requête dans l'onglet Network
   - Aller dans **Headers** → **Request Headers**
   - Chercher : `Authorization`

5. **Vérification finale**
   - ✅ **Résultat attendu** :
   ```
   Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QHRlc3QuY29tIiwiaWF0IjoxNzU...
   ```
   - Le token est automatiquement ajouté par l'intercepteur

---

## ✅ Test 6 : Routes Publiques vs Privées

### Objectif
Vérifier que les routes publiques restent accessibles sans authentification.

### Étapes à suivre

1. **S'assurer d'être déconnecté**
   - `localStorage.removeItem('token')`

2. **Tester les routes publiques**
   - `http://localhost:3000/` → ✅ Accessible (HomePage)
   - `http://localhost:3000/login` → ✅ Accessible (LoginPage)
   - `http://localhost:3000/register` → ✅ Accessible (RegisterPage)

3. **Tester les routes privées**
   - `http://localhost:3000/notes` → ❌ Redirige vers `/login`
   - `http://localhost:3000/notes/123` → ❌ Redirige vers `/login`

4. **Se connecter et retester**
   - Se connecter normalement
   - `http://localhost:3000/login` → ✅ Redirige vers `/notes` (déjà connecté)
   - `http://localhost:3000/notes` → ✅ Accessible

---

## 🔍 Débogage Avancé

### Ajouter des logs dans l'intercepteur

Modifier temporairement `src/services/api.ts` :

```typescript
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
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

api.interceptors.response.use(
  (response) => {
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
```

### Vérifier l'état du store

Ajouter temporairement dans un composant :

```tsx
import { useStore } from '../context/useStore';

const DebugPanel = () => {
  const state = useStore();
  
  return (
    <div style={{ 
      position: 'fixed', 
      bottom: 10, 
      right: 10, 
      background: 'black', 
      color: 'lime', 
      padding: '10px',
      fontSize: '12px',
      fontFamily: 'monospace'
    }}>
      <div>🔐 Auth: {state.isAuthenticated ? '✅' : '❌'}</div>
      <div>👤 User: {state.user?.username || 'None'}</div>
      <div>🎫 Token: {state.token ? '✅' : '❌'}</div>
    </div>
  );
};
```

---

## 📋 Checklist de Validation

Cocher chaque test réussi :

- [ ] **Test 1** : Suppression manuelle du token → Accès bloqué
- [ ] **Test 2** : Token invalide → Erreur 401 gérée correctement
- [ ] **Test 3** : Accès direct sans auth → Redirection vers /login
- [ ] **Test 4** : Persistance de session → Token conservé après refresh
- [ ] **Test 5** : Intercepteur de requêtes → Token ajouté automatiquement
- [ ] **Test 6** : Routes publiques/privées → Comportement correct

---

## 🎯 Résultat Attendu Global

Après avoir effectué tous les tests, vous devez constater que :

1. ✅ **Aucune route privée n'est accessible sans token valide**
2. ✅ **Les erreurs 401 déconnectent automatiquement l'utilisateur**
3. ✅ **Le token est automatiquement ajouté à toutes les requêtes API**
4. ✅ **L'état du store reste synchronisé avec localStorage**
5. ✅ **Les routes publiques restent accessibles sans authentification**
6. ✅ **La session persiste entre les rechargements de page**

---

## 🚨 Problèmes Courants et Solutions

### Problème 1 : Redirection infinie vers /login

**Cause** : Le store n'est pas correctement initialisé

**Solution** :
- Vérifier que `AuthProvider` appelle `initializeAuth()` au démarrage
- Vérifier que `isAuthenticated` est bien mis à jour

### Problème 2 : Token présent mais accès refusé

**Cause** : Incohérence entre localStorage et le store

**Solution** :
- Vérifier la double vérification dans `PrivateRoute`
- S'assurer que `login()` met bien à jour `isAuthenticated`

### Problème 3 : Erreur 401 non gérée

**Cause** : L'intercepteur ne fonctionne pas

**Solution** :
- Vérifier que `api.ts` exporte bien l'instance configurée
- S'assurer que tous les services utilisent cette instance

---

## 📝 Rapport de Test

Après avoir effectué les tests, documenter les résultats :

```
Date: _______________
Testeur: _______________

Test 1 - Suppression token: [ PASS / FAIL ]
Test 2 - Token invalide: [ PASS / FAIL ]
Test 3 - Accès direct: [ PASS / FAIL ]
Test 4 - Persistance: [ PASS / FAIL ]
Test 5 - Intercepteur: [ PASS / FAIL ]
Test 6 - Routes: [ PASS / FAIL ]

Notes:
_________________________________
_________________________________
_________________________________
```
