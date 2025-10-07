import api from './api';
import type { Tag } from '../types';

/**
 * Service de gestion des tags
 * Utilise l'instance API sécurisée avec intercepteurs JWT
 */
class TagsService {
  /**
   * Récupère tous les tags disponibles
   * 
   * @returns Liste de tous les tags
   */
  async getAllTags(): Promise<Tag[]> {
    const response = await api.get<Tag[]>('/v1/tags');
    return response.data;
  }

  /**
   * Récupère les tags utilisés par l'utilisateur authentifié
   * 
   * @returns Liste des tags de l'utilisateur
   */
  async getMyTags(): Promise<Tag[]> {
    const response = await api.get<Tag[]>('/v1/tags/my-tags');
    return response.data;
  }

  /**
   * Crée un nouveau tag
   * 
   * @param label - Label du tag à créer
   * @returns Le tag créé
   */
  async createTag(label: string): Promise<Tag> {
    const response = await api.post<Tag>('/v1/tags', { label });
    return response.data;
  }

  /**
   * Supprime un tag
   * 
   * @param id - ID du tag à supprimer
   */
  async deleteTag(id: number): Promise<void> {
    await api.delete(`/v1/tags/${id}`);
  }
}

// Export d'une instance unique (Singleton)
export const tagsService = new TagsService();
export default tagsService;
