# 📝 Guide NotesListPage - Implémentation Complète

## 🎯 Vue d'ensemble

La `NotesListPage` est une page complète avec recherche, filtres, pagination et UX avancée (skeleton loaders, empty states).

---

## 📦 Architecture des Fichiers

### 1. Service Notes (`src/services/notes.service.ts`)

```typescript
class NotesService {
  async getNotes(params: GetNotesParams): Promise<PaginatedResponse<Note>>
  async getNoteById(id: number): Promise<Note>
  async createNote(data: CreateNoteDto): Promise<Note>
  async updateNote(id: number, data: UpdateNoteDto): Promise<Note>
  async deleteNote(id: number): Promise<void>
  async shareNote(noteId: number, email: string, permission: 'READ' | 'WRITE'): Promise<void>
  async generatePublicLink(noteId: number): Promise<{ url: string }>
}
```

**Points clés** :
- ✅ Utilise l'instance `api` sécurisée (avec intercepteurs JWT)
- ✅ Gère la pagination côté serveur
- ✅ Supporte les filtres (query, tag, visibility)
- ✅ Retourne des réponses typées

### 2. Composants UI

#### Skeleton Loader (`src/components/ui/skeleton.tsx`)
```typescript
<NotesListSkeleton count={6} />
```
- Affiche 6 cartes de notes en animation de chargement
- Utilise `animate-pulse` de Tailwind

#### Empty State (`src/components/ui/empty-state.tsx`)
```typescript
<EmptyState
  type="no-notes" | "no-results" | "no-filter-results"
  action={<Button>...</Button>}
/>
```
- 3 types d'empty states selon le contexte
- Personnalisable avec actions (boutons)

### 3. NotesListPage (`src/pages/NotesListPage.tsx`)

**État local** :
```typescript
const [notes, setLocalNotes] = useState<Note[]>([]);
const [loading, setLoading] = useState(true);
const [searchQuery, setSearchQuery] = useState('');
const [visibilityFilter, setVisibilityFilter] = useState<VisibilityFilter>('ALL');
const [totalNotes, setTotalNotes] = useState(0);
const [currentPage, setCurrentPage] = useState(0);
```

---

## 🔄 Flux de Données

### 1. Initialisation

```
Component Mount
     ↓
useEffect(() => fetchNotes())
     ↓
notesService.getNotes(params)
     ↓
API Call: GET /api/v1/notes?page=0&size=12
     ↓
Backend Response (PaginatedResponse)
     ↓
setLocalNotes(response.content)
setTotalNotes(response.totalElements)
     ↓
Affichage des notes
```

### 2. Changement de Filtre

```
User clicks "Privées"
     ↓
handleVisibilityChange('PRIVATE')
     ↓
setVisibilityFilter('PRIVATE')
setCurrentPage(0)
     ↓
useEffect détecte le changement
     ↓
fetchNotes() avec nouveau filtre
     ↓
API Call: GET /api/v1/notes?visibility=PRIVATE&page=0&size=12
     ↓
Mise à jour des notes affichées
```

### 3. Recherche

```
User types "React"
     ↓
onChange={(e) => setSearchQuery(e.target.value)}
     ↓
setSearchQuery('React')
     ↓
useEffect détecte le changement
     ↓
fetchNotes() avec query
     ↓
API Call: GET /api/v1/notes?query=React&page=0&size=12
     ↓
Affichage des résultats filtrés
```

---

## 🔗 Synchronisation URL/État

### useEffect pour synchroniser les paramètres URL

```typescript
useEffect(() => {
  const params: Record<string, string> = {};
  
  if (searchQuery) params.query = searchQuery;
  if (visibilityFilter !== 'ALL') params.visibility = visibilityFilter;
  if (currentPage > 0) params.page = currentPage.toString();

  setSearchParams(params);
}, [searchQuery, visibilityFilter, currentPage, setSearchParams]);
```

**Résultat** :
- Recherche "React" + Filtre "SHARED" → URL: `/notes?query=React&visibility=SHARED`
- Permet de partager des liens avec filtres pré-appliqués
- Conserve l'état lors du refresh de la page

---

## 🎨 États de l'UI

### 1. Loading State (Skeleton)

```typescript
{loading && <NotesListSkeleton count={6} />}
```

**Quand** : Pendant le chargement initial ou après un changement de filtre

**Affichage** :
- 6 cartes de notes avec animation de pulsation
- Simule la structure réelle des cartes

### 2. Empty State (Aucune note)

```typescript
{!loading && notes.length === 0 && (
  <EmptyState
    type={getEmptyStateType()}
    action={<Button onClick={handleCreateNote}>Créer ma première note</Button>}
  />
)}
```

**Types** :
- `no-notes` : Aucune note créée
- `no-filter-results` : Aucun résultat pour les filtres actuels

### 3. Success State (Notes affichées)

```typescript
{!loading && notes.length > 0 && (
  <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
    {notes.map((note) => <NoteCard key={note.id} note={note} />)}
  </div>
)}
```

---

## 🔍 Composants de Recherche/Filtres

### Barre de Recherche

```tsx
<div className="relative mb-4">
  <Search className="absolute left-3 top-1/2 transform -translate-y-1/2" />
  <Input
    type="text"
    placeholder="Rechercher par titre..."
    value={searchQuery}
    onChange={(e) => setSearchQuery(e.target.value)}
    className="pl-10 pr-10"
  />
  {searchQuery && (
    <button onClick={handleClearSearch}>
      <X className="h-5 w-5" />
    </button>
  )}
</div>
```

**Fonctionnalités** :
- ✅ Icône de recherche à gauche
- ✅ Bouton "X" pour effacer (si recherche active)
- ✅ Mise à jour en temps réel

### Filtres de Visibilité (Chips/Onglets)

```tsx
<div className="flex flex-wrap gap-2">
  <Button
    variant={visibilityFilter === 'ALL' ? 'default' : 'outline'}
    size="sm"
    onClick={() => handleVisibilityChange('ALL')}
  >
    <FileText className="h-4 w-4 mr-2" />
    Toutes
  </Button>
  {/* Autres filtres... */}
</div>
```

**Filtres disponibles** :
- 🔵 **Toutes** : Affiche toutes les notes
- 🔒 **Privées** : Notes non partagées
- 👥 **Partagées** : Notes partagées avec d'autres utilisateurs
- 🌐 **Publiques** : Notes accessibles via lien public

---

## 📊 Statistiques Rapides

```tsx
<div className="grid grid-cols-1 md:grid-cols-3 gap-4">
  <Card>
    <BarChart3 /> {totalNotes} Notes totales
  </Card>
  <Card>
    <Lock /> {notes.filter(n => !n.shared).length} Notes privées
  </Card>
  <Card>
    <Users /> {notes.filter(n => n.shared).length} Notes partagées
  </Card>
</div>
```

---

## 🧪 Validation - Tests Manuels

### Test 1 : Recherche

**Étapes** :
1. Ouvrir `/notes`
2. Taper "React" dans la barre de recherche
3. Observer l'URL : `/notes?query=React`
4. Vérifier que seules les notes contenant "React" s'affichent

**Résultat attendu** :
- ✅ URL mise à jour automatiquement
- ✅ Appel API avec `?query=React`
- ✅ Filtrage côté serveur

### Test 2 : Filtres de Visibilité

**Étapes** :
1. Cliquer sur "Privées"
2. Observer l'URL : `/notes?visibility=PRIVATE`
3. Vérifier que seules les notes privées s'affichent

**Résultat attendu** :
- ✅ Bouton "Privées" devient actif (variant="default")
- ✅ URL mise à jour
- ✅ Appel API avec `?visibility=PRIVATE`

### Test 3 : Combinaison Recherche + Filtre

**Étapes** :
1. Rechercher "React"
2. Cliquer sur "Partagées"
3. Observer l'URL : `/notes?query=React&visibility=SHARED`

**Résultat attendu** :
- ✅ URL contient les deux paramètres
- ✅ Appel API avec les deux filtres
- ✅ Résultats filtrés correctement

### Test 4 : Loading State

**Étapes** :
1. Ouvrir DevTools → Network → Throttling → Slow 3G
2. Rafraîchir la page `/notes`
3. Observer les skeleton loaders

**Résultat attendu** :
- ✅ 6 cartes skeleton s'affichent pendant le chargement
- ✅ Animation de pulsation visible
- ✅ Transition fluide vers les vraies cartes

### Test 5 : Empty State

**Étapes** :
1. Rechercher un terme qui n'existe pas (ex: "zzzzz")
2. Observer l'empty state

**Résultat attendu** :
- ✅ Icône de recherche affichée
- ✅ Message "Aucun résultat trouvé"
- ✅ Suggestion de modifier la recherche

---

## 🔧 Code de Validation

### Vérifier les paramètres envoyés à l'API

Ajouter temporairement dans `fetchNotes()` :

```typescript
const fetchNotes = useCallback(async () => {
  setLoading(true);
  try {
    const params: GetNotesParams = {
      page: currentPage,
      size: 12,
    };

    if (searchQuery.trim()) {
      params.query = searchQuery.trim();
    }

    if (visibilityFilter !== 'ALL') {
      params.visibility = visibilityFilter as 'PRIVATE' | 'SHARED' | 'PUBLIC';
    }

    // 🔍 LOG POUR VALIDATION
    console.log('📡 Fetching notes with params:', params);
    console.log('🔗 URL will be:', `/api/v1/notes?${new URLSearchParams(params as any)}`);

    const response = await notesService.getNotes(params);
    
    // 🔍 LOG POUR VALIDATION
    console.log('✅ Response:', {
      totalNotes: response.totalElements,
      notesCount: response.content.length,
      currentPage: response.number
    });

    setLocalNotes(response.content);
    setTotalNotes(response.totalElements);
    setNotes(response.content);
  } catch (error: any) {
    console.error('❌ Error fetching notes:', error);
    toast.error('Erreur lors du chargement des notes');
    setLocalNotes([]);
  } finally {
    setLoading(false);
  }
}, [searchQuery, visibilityFilter, currentPage, setNotes]);
```

### Vérifier la synchronisation URL

Ouvrir la console et observer :

```
📡 Fetching notes with params: { query: 'React', visibility: 'SHARED', page: 0, size: 12 }
🔗 URL will be: /api/v1/notes?query=React&visibility=SHARED&page=0&size=12
✅ Response: { totalNotes: 5, notesCount: 5, currentPage: 0 }
```

---

## 📋 Checklist de Validation Finale

### Service Notes
- [x] `notesService.getNotes()` créé
- [x] Accepte les paramètres `query`, `tag`, `visibility`, `page`, `size`
- [x] Utilise l'instance `api` sécurisée
- [x] Retourne `PaginatedResponse<Note>`

### Composants UI
- [x] `Skeleton` et `NotesListSkeleton` créés
- [x] `EmptyState` avec 3 types différents
- [x] Animations fluides (pulse, transitions)

### NotesListPage
- [x] Barre de recherche fonctionnelle
- [x] Filtres de visibilité (4 options)
- [x] Gestion d'état avec `useState`
- [x] `useEffect` pour charger les notes
- [x] `useCallback` pour optimiser `fetchNotes`
- [x] Synchronisation URL avec `useSearchParams`

### UX Avancée
- [x] Skeleton loaders pendant le chargement
- [x] Empty states contextuels
- [x] Statistiques rapides (3 cartes)
- [x] Cartes de notes cliquables
- [x] Badges de visibilité avec icônes

### Validation
- [x] Recherche met à jour l'URL
- [x] Filtres mettent à jour l'URL
- [x] Changement de filtre déclenche `fetchNotes()`
- [x] Loading state s'affiche correctement
- [x] Empty state s'affiche si aucun résultat

---

## 🎉 Résultat Final

La `NotesListPage` est maintenant **complète et production-ready** avec :

1. ✅ **Service API** : `notesService.getNotes()` avec filtres et pagination
2. ✅ **Recherche** : Barre de recherche en temps réel
3. ✅ **Filtres** : 4 filtres de visibilité (Toutes, Privées, Partagées, Publiques)
4. ✅ **Gestion d'état** : `useState` + `useEffect` + `useCallback`
5. ✅ **Synchronisation URL** : Paramètres reflétés dans l'URL
6. ✅ **UX avancée** : Skeleton loaders + Empty states
7. ✅ **Statistiques** : 3 cartes de stats en temps réel

**Tous les objectifs sont atteints !** 🚀
