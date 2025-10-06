import { create } from 'zustand';
import type { User, Note } from '../types';

// Interface pour le state global
interface AppState {
  // Auth
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  
  // Notes
  notes: Note[];
  selectedNote: Note | null;
  
  // Actions Auth
  setUser: (user: User | null) => void;
  setToken: (token: string | null) => void;
  setLoading: (loading: boolean) => void;
  login: (user: User, token: string) => void;
  logout: () => void;
  initializeAuth: () => Promise<void>;
  
  // Actions Notes
  setNotes: (notes: Note[]) => void;
  addNote: (note: Note) => void;
  updateNote: (id: number, note: Partial<Note>) => void;
  deleteNote: (id: number) => void;
  setSelectedNote: (note: Note | null) => void;
}

// Création du store Zustand
export const useStore = create<AppState>((set) => ({
  // État initial
  user: null,
  token: localStorage.getItem('token'),
  isAuthenticated: !!localStorage.getItem('token'),
  isLoading: false,
  notes: [],
  selectedNote: null,
  
  // Actions Auth
  setUser: (user) => set({ user }),
  
  setToken: (token) => {
    if (token) {
      localStorage.setItem('token', token);
    } else {
      localStorage.removeItem('token');
    }
    set({ token, isAuthenticated: !!token });
  },
  
  setLoading: (loading) => set({ isLoading: loading }),
  
  login: (user, token) => {
    localStorage.setItem('token', token);
    set({ 
      user, 
      token, 
      isAuthenticated: true 
    });
  },
  
  logout: () => {
    localStorage.removeItem('token');
    set({ 
      user: null, 
      token: null, 
      isAuthenticated: false,
      notes: [],
      selectedNote: null 
    });
  },
  
  /**
   * Initialise l'authentification au démarrage de l'app
   * Récupère les données utilisateur si un token existe
   */
  initializeAuth: async () => {
    const token = localStorage.getItem('token');
    if (!token) {
      set({ isAuthenticated: false, user: null });
      return;
    }

    set({ isLoading: true });
    try {
      // Importer dynamiquement pour éviter les dépendances circulaires
      const { authService } = await import('../services/auth.service');
      const user = await authService.getCurrentUser();
      set({ user, isAuthenticated: true, token });
    } catch (error: any) {
      // Ne supprimer le token que si on est sûr qu'il est invalide (401)
      // Si c'est une autre erreur (réseau, serveur indisponible, etc.), garder le token
      if (error.response?.status === 401) {
        localStorage.removeItem('token');
        set({ user: null, token: null, isAuthenticated: false });
      } else {
        // Garder le token et l'état actuel si erreur réseau
        console.warn('Erreur lors de la récupération du profil utilisateur:', error);
        set({ isAuthenticated: true }); // Garder l'état authentifié même si requête échoue
      }
    } finally {
      set({ isLoading: false });
    }
  },
  
  // Actions Notes
  setNotes: (notes) => set({ notes }),
  
  addNote: (note) => set((state) => ({ 
    notes: [...state.notes, note] 
  })),
  
  updateNote: (id, updatedNote) => set((state) => ({
    notes: state.notes.map((note) =>
      note.id === id ? { ...note, ...updatedNote } : note
    ),
    selectedNote: state.selectedNote?.id === id 
      ? { ...state.selectedNote, ...updatedNote } 
      : state.selectedNote
  })),
  
  deleteNote: (id) => set((state) => ({
    notes: state.notes.filter((note) => note.id !== id),
    selectedNote: state.selectedNote?.id === id ? null : state.selectedNote
  })),
  
  setSelectedNote: (note) => set({ selectedNote: note }),
}));

export default useStore;
