import api from './api';
import type { AuthResponse, LoginCredentials, RegisterData, User } from '../types';

/**
 * Service d'authentification
 * Gère les appels API pour login, register et récupération du profil utilisateur
 */
class AuthService {
  /**
   * Connexion utilisateur
   * @param credentials - Email et mot de passe
   * @returns Token JWT et données utilisateur
   */
  async login(credentials: LoginCredentials): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/v1/auth/login', credentials);
    return response.data;
  }

  /**
   * Inscription utilisateur
   * @param data - Username, email et mot de passe
   * @returns Token JWT et données utilisateur
   */
  async register(data: RegisterData): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/v1/auth/register', data);
    return response.data;
  }

  /**
   * Récupère le profil de l'utilisateur connecté
   * Nécessite un token JWT valide
   * @returns Données utilisateur
   */
  async getCurrentUser(): Promise<User> {
    const response = await api.get<User>('/v1/auth/me');
    return response.data;
  }

  /**
   * Déconnexion (côté client uniquement)
   * Supprime le token du localStorage
   */
  logout(): void {
    localStorage.removeItem('token');
  }

  /**
   * Vérifie si un token existe dans le localStorage
   * @returns true si un token existe
   */
  hasToken(): boolean {
    return !!localStorage.getItem('token');
  }

  /**
   * Récupère le token du localStorage
   * @returns Le token JWT ou null
   */
  getToken(): string | null {
    return localStorage.getItem('token');
  }

  /**
   * Stocke le token dans le localStorage
   * @param token - Token JWT à stocker
   */
  setToken(token: string): void {
    localStorage.setItem('token', token);
  }
}

// Export d'une instance unique (Singleton)
export const authService = new AuthService();
export default authService;
