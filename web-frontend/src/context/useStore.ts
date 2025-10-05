import { create } from 'zustand';
import type { User, Note } from '../types';

// Interface pour le state global
interface AppState {
  // Auth
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  
  // Notes
  notes: Note[];
  selectedNote: Note | null;
  
  // Actions Auth
  setUser: (user: User | null) => void;
  setToken: (token: string | null) => void;
  login: (user: User, token: string) => void;
  logout: () => void;
  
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
