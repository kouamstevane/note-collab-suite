import api from './api';
import type { Note, CreateNoteDto, UpdateNoteDto } from '../types';

/**
 * Paramètres de recherche et filtrage des notes
 */
export interface GetNotesParams {
  query?: string;        // Recherche par titre
  tag?: string;          // Filtrage par tag
  visibility?: 'PRIVATE' | 'SHARED' | 'PUBLIC';  // Filtrage par visibilité
  page?: number;         // Numéro de page (pagination)
  size?: number;         // Nombre d'éléments par page
}

/**
 * Réponse paginée du backend
 */
export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

/**
 * Service de gestion des notes
 * Utilise l'instance API sécurisée avec intercepteurs JWT
 */
class NotesService {
  /**
   * Récupère la liste des notes avec filtres et pagination
   * 
   * @param params - Paramètres de recherche et filtrage
   * @returns Liste paginée des notes
   * 
   * @example
   * ```typescript
   * // Recherche simple
   * const notes = await notesService.getNotes({ query: 'React' });
   * 
   * // Avec filtres et pagination
   * const notes = await notesService.getNotes({
   *   query: 'React',
   *   visibility: 'SHARED',
   *   page: 0,
   *   size: 10
   * });
   * ```
   */
  async getNotes(params: GetNotesParams = {}): Promise<PaginatedResponse<Note>> {
    const response = await api.get<PaginatedResponse<Note>>('/v1/notes', {
      params: {
        query: params.query || undefined,
        tag: params.tag || undefined,
        visibility: params.visibility || undefined,
        page: params.page ?? 0,
        size: params.size ?? 20,
      },
    });
    return response.data;
  }

  /**
   * Récupère une note par son ID
   * 
   * @param id - ID de la note
   * @returns La note demandée
   */
  async getNoteById(id: number): Promise<Note> {
    const response = await api.get<Note>(`/v1/notes/${id}`);
    return response.data;
  }

  /**
   * Crée une nouvelle note
   * 
   * @param data - Données de la note à créer
   * @returns La note créée
   */
  async createNote(data: CreateNoteDto): Promise<Note> {
    const response = await api.post<Note>('/v1/notes', data);
    return response.data;
  }

  /**
   * Met à jour une note existante
   * 
   * @param id - ID de la note
   * @param data - Données à mettre à jour
   * @returns La note mise à jour
   */
  async updateNote(id: number, data: UpdateNoteDto): Promise<Note> {
    const response = await api.put<Note>(`/v1/notes/${id}`, data);
    return response.data;
  }

  /**
   * Supprime une note
   * 
   * @param id - ID de la note à supprimer
   */
  async deleteNote(id: number): Promise<void> {
    await api.delete(`/v1/notes/${id}`);
  }

  /**
   * Récupère toutes les notes partagées avec l'utilisateur authentifié
   * 
   * @returns Liste des notes partagées avec moi
   */
  async getSharedWithMeNotes(): Promise<Note[]> {
    const response = await api.get<Note[]>('/v1/notes/shared-with-me');
    return response.data;
  }

  /**
   * Récupère la liste des utilisateurs avec qui une note est partagée
   * 
   * @param noteId - ID de la note
   * @returns Liste des emails
   */
  async getSharedUsers(noteId: number): Promise<string[]> {
    const response = await api.get<string[]>(`/v1/notes/${noteId}/shared-users`);
    return response.data;
  }

  /**
   * Récupère le lien public d'une note (s'il existe)
   * 
   * @param noteId - ID de la note
   * @returns URL du lien public ou null
   */
  async getPublicLink(noteId: number): Promise<{ url: string } | null> {
    try {
      const response = await api.get<{ url: string }>(`/v1/notes/${noteId}/public-link`);
      return response.data;
    } catch (error: any) {
      // 404 signifie qu'il n'y a pas de lien public
      if (error.response?.status === 404) {
        return null;
      }
      throw error;
    }
  }

  /**
   * Partage une note avec un utilisateur
   * 
   * @param noteId - ID de la note
   * @param email - Email de l'utilisateur avec qui partager
   * @param permission - Permission accordée ('READ' ou 'WRITE')
   */
  async shareNote(
    noteId: number,
    email: string,
    permission: 'READ' | 'WRITE'
  ): Promise<void> {
    await api.post(`/v1/notes/${noteId}/share`, { email, permission });
  }

  /**
   * Génère un lien public pour une note
   * 
   * @param noteId - ID de la note
   * @returns URL du lien public
   */
  async generatePublicLink(noteId: number): Promise<{ url: string }> {
    const response = await api.post<{ url: string }>(
      `/v1/notes/${noteId}/public-link`
    );
    return response.data;
  }

  /**
   * Révoque le partage d'une note avec un utilisateur
   * 
   * @param noteId - ID de la note
   * @param email - Email de l'utilisateur dont révoquer l'accès
   */
  async revokeShare(noteId: number, email: string): Promise<void> {
    await api.delete(`/v1/notes/${noteId}/share`, {
      data: { email }
    });
  }

  /**
   * Révoque le lien public d'une note
   * 
   * @param noteId - ID de la note
   */
  async revokePublicLink(noteId: number): Promise<void> {
    await api.delete(`/v1/notes/${noteId}/public-link`);
  }
}

// Export d'une instance unique (Singleton)
export const notesService = new NotesService();
export default notesService;
