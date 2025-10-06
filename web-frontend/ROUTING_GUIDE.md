# 🛣️ Guide du Routing - Notes Collaboratives

## 📁 Structure des Routes

### Routes Publiques (sans layout)
- `/ ` → **HomePage** (page d'accueil)
- `/login` → **LoginPage** (connexion)
- `/register` → **RegisterPage** (inscription)
- `/p/:url_token` → **PublicNoteViewPage** (vue publique d'une note partagée)

### Routes Privées (avec MainLayout)
- `/notes` → **NotesListPage** (liste des notes)
- `/notes/:id` → **NoteEditPage** (édition d'une note)

## 🔐 Système de Protection

### PrivateRoute
- **Vérifie** : Token dans `localStorage`
- **Si authentifié** : Affiche les routes enfants avec layout
- **Si non authentifié** : Redirige vers `/login`

### PublicRoute
- **Vérifie** : Token dans `localStorage`
- **Si non authentifié** : Affiche la page demandée
- **Si authentifié** : Redirige vers `/notes`

## 🏗️ Hiérarchie des Routes

```
Routes
├─ / (HomePage) - Publique
├─ PublicRoute (wrapper)
│   ├─ /login (LoginPage)
│   └─ /register (RegisterPage)
├─ /p/:url_token (PublicNoteViewPage) - Publique
└─ PrivateRoute (wrapper)
    └─ MainLayout (Header + Footer)
        ├─ /notes (NotesListPage)
        └─ /notes/:id (NoteEditPage)
```

## 🎯 Composants Clés

### MainLayout (`src/components/layout/MainLayout.tsx`)
- **Contient** : Header, Footer, `<Outlet />`
- **Rôle** : Wrapper partagé pour toutes les routes privées
- **Outlet** : Affiche la page enfant correspondante

### Header (`src/components/layout/Header.tsx`)
- **Affiche** : Logo, navigation, nom d'utilisateur, bouton déconnexion
- **Visible** : Uniquement sur les routes privées

## 🧪 Tests de Navigation

### Scénario 1 : Utilisateur non connecté
1. Accéder à `/` → ✅ HomePage (pas de header)
2. Accéder à `/login` → ✅ LoginPage (pas de header)
3. Accéder à `/notes` → ❌ Redirection vers `/login`

### Scénario 2 : Utilisateur connecté
1. Se connecter → Token stocké dans `localStorage`
2. Accéder à `/notes` → ✅ NotesListPage avec header
3. Accéder à `/notes/123` → ✅ NoteEditPage avec header
4. Accéder à `/login` → ❌ Redirection vers `/notes`
5. Cliquer "Déconnexion" → ✅ Redirection vers `/login`

### Scénario 3 : Note publique
1. Accéder à `/p/abc123` → ✅ PublicNoteViewPage (pas de header, accessible par tous)

## 💡 Avantages des Routes Imbriquées

### ✅ Ce qui est bien
- **Un seul layout** : Pas de duplication du Header/Footer
- **Maintenance facile** : Modifier le layout une seule fois
- **Performance** : Le layout ne se re-rend pas lors du changement de route
- **Structure claire** : Hiérarchie parent/enfant logique

### ❌ L'ancienne approche
```tsx
// Sans routes imbriquées - À ÉVITER
<Route path="/notes" element={<><Header /><NotesListPage /></>} />
<Route path="/notes/:id" element={<><Header /><NoteEditPage /></>} />
// ❌ Duplication du Header !
```

### ✅ La nouvelle approche
```tsx
// Avec routes imbriquées - RECOMMANDÉ
{
  element: <MainLayout />,  // Header défini une fois
  children: [
    { path: '/notes', element: <NotesListPage /> },
    { path: '/notes/:id', element: <NoteEditPage /> },
  ]
}
// ✅ Header partagé via <Outlet />
```

## 🚀 Commandes Utiles

```bash
# Lancer le serveur de dev
npm run dev

# Simuler une connexion (dans la console du navigateur)
localStorage.setItem('token', 'fake-token')

# Se déconnecter (dans la console du navigateur)
localStorage.removeItem('token')
```

## 📝 Prochaines Étapes

- [ ] Implémenter la vraie logique d'authentification
- [ ] Ajouter un loader pour récupérer les données utilisateur
- [ ] Créer les vrais composants de notes (pas les stubs)
- [ ] Ajouter la gestion d'erreurs (ErrorBoundary)
- [ ] Implémenter les breadcrumbs pour la navigation
