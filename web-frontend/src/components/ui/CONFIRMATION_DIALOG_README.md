# Composant ConfirmationDialog

## Description
Composant de dialogue de confirmation réutilisable pour confirmer des actions importantes comme la déconnexion, la suppression, etc.

## Utilisation de base

```tsx
import { useState } from 'react';
import ConfirmationDialog from '../ui/confirmation-dialog';

const MonComposant = () => {
  const [showDialog, setShowDialog] = useState(false);

  const handleActionClick = () => {
    setShowDialog(true);
  };

  const handleConfirm = () => {
    // Action à effectuer après confirmation
    console.log('Action confirmée');
    setShowDialog(false);
  };

  return (
    <>
      <button onClick={handleActionClick}>
        Supprimer l'élément
      </button>

      <ConfirmationDialog
        isOpen={showDialog}
        onClose={() => setShowDialog(false)}
        onConfirm={handleConfirm}
        title="Confirmer la suppression"
        description="Êtes-vous sûr de vouloir supprimer cet élément ? Cette action est irréversible."
        confirmText="Supprimer"
        cancelText="Annuler"
        variant="destructive"
      />
    </>
  );
};
```

## Props

| Prop | Type | Défaut | Description |
|------|------|---------|-------------|
| `isOpen` | `boolean` | - | Contrôle l'affichage du dialogue |
| `onClose` | `() => void` | - | Fonction appelée lors de la fermeture (bouton Annuler ou clic extérieur) |
| `onConfirm` | `() => void` | - | Fonction appelée lors de la confirmation |
| `title` | `string` | - | Titre du dialogue |
| `description` | `string` | - | Description/explication de l'action |
| `confirmText` | `string` | `"Confirmer"` | Texte du bouton de confirmation |
| `cancelText` | `string` | `"Annuler"` | Texte du bouton d'annulation |
| `variant` | `'default' \| 'destructive'` | `'default'` | Style du bouton de confirmation |

## Exemples d'utilisation

### Déconnexion (Header)
```tsx
const [showLogoutDialog, setShowLogoutDialog] = useState(false);

const handleLogoutConfirm = () => {
  logout();
  toast.info('Déconnexion réussie');
  navigate('/login');
  setShowLogoutDialog(false);
};

<ConfirmationDialog
  isOpen={showLogoutDialog}
  onClose={() => setShowLogoutDialog(false)}
  onConfirm={handleLogoutConfirm}
  title="Confirmer la déconnexion"
  description="Êtes-vous sûr de vouloir vous déconnecter ? Vous perdrez l'accès à vos notes actuelles."
  confirmText="Se déconnecter"
  cancelText="Annuler"
  variant="destructive"
/>
```

### Suppression d'une note
```tsx
const [showDeleteDialog, setShowDeleteDialog] = useState(false);

const handleDeleteConfirm = () => {
  deleteNote(noteId);
  setShowDeleteDialog(false);
};

<ConfirmationDialog
  isOpen={showDeleteDialog}
  onClose={() => setShowDeleteDialog(false)}
  onConfirm={handleDeleteConfirm}
  title="Supprimer la note"
  description={`Êtes-vous sûr de vouloir supprimer "${note.title}" ? Cette action est irréversible.`}
  confirmText="Supprimer"
  cancelText="Annuler"
  variant="destructive"
/>
```
