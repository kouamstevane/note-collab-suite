import axios from 'axios';

// URL de base du backend Spring Boot
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

/**
 * Instance Axios configurée pour les appels API
 * 
 * Fonctionnalités :
 * - Ajoute automatiquement le token JWT dans le header Authorization
 * - Gère les erreurs 401 (token expiré/invalide) en déconnectant l'utilisateur
 */
export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * Intercepteur de requêtes
 * Ajoute automatiquement le header Authorization avec le token JWT
 */
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

/**
 * Intercepteur de réponses
 * Gère les erreurs d'authentification (401 Unauthorized)
 * 
 * Note : Utilise une importation dynamique pour éviter les dépendances circulaires
 * avec le store Zustand
 */
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      // Token expiré ou invalide
      // Importation dynamique pour éviter les dépendances circulaires
      const { useStore } = await import('../context/useStore');
      const logout = useStore.getState().logout;
      
      // Déconnexion propre via le store
      logout();
      
      // Redirection vers la page de connexion
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
