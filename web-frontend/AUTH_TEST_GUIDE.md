# 🧪 Guide de Test - Authentification JWT

## 📋 Prérequis

### Backend Spring Boot
Assure-toi que le backend est démarré :
```bash
cd backend-spring
./mvnw spring-boot:run
```

Le backend doit être accessible sur : `http://localhost:8080`

### Frontend React
```bash
cd web-frontend
npm run dev
```

Le frontend doit être accessible sur : `http://localhost:3000`

---

## 🔍 Tests à Effectuer

### ✅ **Test 1 : Inscription d'un Nouvel Utilisateur**

#### Étapes :
1. Ouvrir `http://localhost:3000/register`
2. Remplir le formulaire :
   - **Username** : `testuser`
   - **Email** : `test@example.com`
   - **Password** : `password123`
   - **Confirmer** : `password123`
3. Cliquer sur "S'inscrire"

#### Résultats Attendus :
- ✅ Toast de succès : "Bienvenue testuser ! Votre compte a été créé."
- ✅ Redirection vers `/notes`
- ✅ Header visible avec le nom d'utilisateur
- ✅ **Token visible dans localStorage** (F12 → Application → Local Storage)

#### Vérification dans le navigateur :
```javascript
// Ouvrir la console (F12)
console.log('Token:', localStorage.getItem('token'));
// Devrait afficher un token JWT (ex: eyJhbGciOiJIUzI1NiIs...)
```

---

### ✅ **Test 2 : Déconnexion**

#### Étapes :
1. Cliquer sur le bouton "🚪 Déconnexion" dans le Header
2. Observer le comportement

#### Résultats Attendus :
- ✅ Toast : "Déconnexion réussie"
- ✅ Redirection vers `/login`
- ✅ **Token supprimé du localStorage**

#### Vérification :
```javascript
// Console
console.log('Token après logout:', localStorage.getItem('token'));
// Devrait afficher: null
```

---

### ✅ **Test 3 : Connexion avec Compte Existant**

#### Étapes :
1. Aller sur `/login`
2. Entrer les identifiants :
   - **Email** : `test@example.com`
   - **Password** : `password123`
3. Cliquer sur "Se connecter"

#### Résultats Attendus :
- ✅ Toast : "Bienvenue testuser !"
- ✅ Redirection vers `/notes`
- ✅ Store Zustand mis à jour :
  ```javascript
  // Console
  const state = window.__ZUSTAND_DEVTOOLS_STATE__;
  // Vérifier que user et isAuthenticated sont définis
  ```

---

### ✅ **Test 4 : Validation des Formulaires**

#### Test 4.1 - Email invalide
1. Aller sur `/login`
2. Entrer : `invalidemail` (sans @)
3. Cliquer sur "Se connecter"

**Attendu** : Message d'erreur "Email invalide"

#### Test 4.2 - Mot de passe court
1. Aller sur `/register`
2. Entrer un mot de passe de moins de 6 caractères : `123`

**Attendu** : Message "Le mot de passe doit contenir au moins 6 caractères"

#### Test 4.3 - Mots de passe non correspondants
1. Aller sur `/register`
2. **Password** : `password123`
3. **Confirmer** : `different123`

**Attendu** : Message "Les mots de passe ne correspondent pas"

---

### ✅ **Test 5 : Protection des Routes**

#### Test 5.1 - Route privée sans token
1. Se déconnecter si connecté
2. Essayer d'accéder à `/notes` directement

**Attendu** : Redirection automatique vers `/login`

#### Test 5.2 - Route publique avec token
1. Se connecter
2. Essayer d'accéder à `/login`

**Attendu** : Redirection automatique vers `/notes`

---

### ✅ **Test 6 : Persistance de la Session**

#### Étapes :
1. Se connecter
2. Vérifier que tu es bien sur `/notes`
3. **Rafraîchir la page (F5)**
4. Observer le comportement

#### Résultats Attendus :
- ✅ Tu restes connecté (pas de redirection vers login)
- ✅ Le token est toujours dans localStorage
- ✅ Les données utilisateur sont chargées

---

### ✅ **Test 7 : Gestion des Erreurs Backend**

#### Test 7.1 - Email déjà utilisé (Register)
1. S'inscrire avec `test@example.com` (déjà utilisé)

**Attendu** : Toast d'erreur du backend (ex: "Email déjà utilisé")

#### Test 7.2 - Identifiants incorrects (Login)
1. Se connecter avec un mauvais mot de passe

**Attendu** : Toast "Email ou mot de passe incorrect"

---

### ✅ **Test 8 : Vérification du Token JWT**

#### Inspection du localStorage :
1. Se connecter
2. Ouvrir DevTools (F12)
3. Aller dans **Application** → **Local Storage** → `http://localhost:3000`
4. Vérifier la clé `token`

#### Décodage du Token (optionnel) :
```javascript
// Console
const token = localStorage.getItem('token');
const payload = JSON.parse(atob(token.split('.')[1]));
console.log('Token Payload:', payload);

// Devrait afficher :
// {
//   "sub": "test@example.com",
//   "exp": 1234567890,
//   "iat": 1234567890
// }
```

---

### ✅ **Test 9 : Intercepteur Axios**

#### Vérification que le token est envoyé automatiquement :
1. Se connecter
2. Ouvrir **DevTools** → **Network**
3. Naviguer vers `/notes` (appel API)
4. Cliquer sur la requête dans Network
5. Vérifier les **Request Headers**

**Attendu** : 
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```

---

### ✅ **Test 10 : Token Expiré**

#### Simulation :
1. Se connecter
2. Dans la console :
   ```javascript
   localStorage.setItem('token', 'fake-expired-token');
   location.reload();
   ```

**Attendu** : 
- ✅ Redirection vers `/login`
- ✅ Token supprimé du localStorage
- ✅ Intercepteur détecte l'erreur 401

---

## 🛠️ Outils de Débogage

### Vérifier l'état du Store Zustand
```javascript
// Console navigateur
import { useStore } from './context/useStore';
const state = useStore.getState();
console.log('Auth State:', {
  user: state.user,
  token: state.token,
  isAuthenticated: state.isAuthenticated
});
```

### Simuler une connexion manuelle
```javascript
// Forcer un token
localStorage.setItem('token', 'votre-token-jwt');
location.reload();
```

### Nettoyer le localStorage
```javascript
localStorage.clear();
location.reload();
```

---

## 📊 Checklist Complète

- [ ] ✅ Inscription fonctionne
- [ ] ✅ Token stocké dans localStorage
- [ ] ✅ Connexion fonctionne
- [ ] ✅ Déconnexion fonctionne
- [ ] ✅ Token supprimé à la déconnexion
- [ ] ✅ Validation email fonctionne
- [ ] ✅ Validation mot de passe fonctionne
- [ ] ✅ Confirmation mot de passe fonctionne
- [ ] ✅ Route privée protégée (redirection si non connecté)
- [ ] ✅ Route publique protégée (redirection si connecté)
- [ ] ✅ Session persiste après refresh
- [ ] ✅ Erreurs backend affichées
- [ ] ✅ Token envoyé dans les requêtes (Authorization header)
- [ ] ✅ Token expiré géré correctement (401 → logout)

---

## 🐛 Problèmes Courants

### Problème : "Network Error" lors de la connexion
**Solution** : Vérifier que le backend est démarré sur `http://localhost:8080`

### Problème : CORS error
**Solution** : Vérifier la configuration CORS dans le backend Spring
```java
// CorsConfig.java doit autoriser localhost:3000
configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
```

### Problème : Token non envoyé dans les requêtes
**Solution** : Vérifier l'intercepteur Axios dans `services/api.ts`

### Problème : Session perdue au refresh
**Solution** : Vérifier que le token est bien dans localStorage (pas sessionStorage)

---

## 🎯 Prochaines Étapes

Après validation :
- [ ] Implémenter le refresh token
- [ ] Ajouter un timer d'expiration du token
- [ ] Créer un composant AuthProvider pour initialiser l'auth au démarrage
- [ ] Ajouter la gestion du "Remember Me"
- [ ] Implémenter la récupération de mot de passe
