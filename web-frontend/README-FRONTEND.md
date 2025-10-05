# 🗒️ Frontend - Gestion de Notes Collaboratives

Application React + TypeScript avec Vite pour la gestion de notes collaboratives.

## 📋 Structure du projet

```
/src/
  /components/     # Composants réutilisables
  /pages/          # Pages de l'application
  /context/        # Store Zustand (state management)
  /services/       # Configuration API (Axios)
  /routes/         # Configuration du routing
  /assets/         # Images, fonts, etc.
  /types/          # Types TypeScript
```

## 🚀 Démarrage rapide

### 1. Copier le fichier de configuration

```bash
cp .env.example .env
```

### 2. Modifier l'URL du backend si nécessaire

Ouvrir `.env` et ajuster :
```
VITE_API_URL=http://localhost:8080/api
```

### 3. Démarrer le serveur de développement

```bash
npm run dev
```

L'application démarrera sur **http://localhost:3000**

## 📦 Technologies utilisées

### **Core**
- ⚛️ **React 19** - Library UI
- 📘 **TypeScript 5.9** - Typage statique
- ⚡ **Vite** - Build tool rapide

### **Routing & State**
- 🛣️ **React Router DOM** v7 - Navigation
- 🐻 **Zustand** v5 - State management

### **HTTP & Notifications**
- 🌐 **Axios** - Client HTTP
- 🔔 **React Toastify** - Notifications toast

### **Markdown**
- 📝 **Markdown-it** - Parser Markdown

## 📝 Scripts disponibles

```bash
# Développement (port 3000, auto-open browser)
npm run dev

# Build production
npm run build

# Prévisualiser le build
npm run preview

# Lint du code
npm run lint
```

## 🔐 Authentification

Le token JWT est stocké dans `localStorage` et automatiquement ajouté aux requêtes via l'intercepteur Axios (`services/api.ts`).

## 🛣️ Routes disponibles

- `/` - Page d'accueil
- `/login` - Connexion (route publique)
- `/register` - Inscription (route publique)
- `/notes` - Liste des notes (route protégée)

## 🔧 Configuration Axios

L'instance Axios est configurée dans `src/services/api.ts` :
- Base URL depuis `.env`
- Intercepteur pour ajouter le token JWT
- Gestion automatique de l'expiration du token (401)

## 📊 Store Zustand

Le state global est géré dans `src/context/useStore.ts` :

```typescript
// Accès au store
const { user, notes, login, logout } = useStore();

// Accès sélectif (optimisé)
const isAuthenticated = useStore((state) => state.isAuthenticated);
```

## 🎨 TODO - Améliorations futures

- [ ] Ajouter un éditeur Markdown avec preview
- [ ] Implémenter les collaborations
- [ ] Ajouter le partage de notes
- [ ] Améliorer le design avec Tailwind CSS
- [ ] Ajouter des tests unitaires (Vitest)
- [ ] Ajouter des tests E2E (Playwright)

## 🤝 Connexion avec le backend

Assurez-vous que le backend Spring Boot est démarré sur `http://localhost:8080` avant de tester l'authentification.
