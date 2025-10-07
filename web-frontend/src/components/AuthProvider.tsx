import { useEffect } from 'react';
import { useStore } from '../context/useStore';

/**
 * AuthProvider - Initialise l'authentification au démarrage de l'app
 * 
 * Ce composant :
 * - Vérifie si un token existe dans localStorage
 * - Si oui, récupère les données utilisateur depuis le backend
 * - Met à jour le store Zustand avec les données
 * - Gère les cas où le token est expiré/invalide
 */
const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const { initializeAuth, isLoading } = useStore();

  useEffect(() => {
    // Initialiser l'authentification au montage du composant
    initializeAuth();
  }, [initializeAuth]);

  // Afficher un loader pendant la vérification du token
  if (isLoading) {
    return (
      <div style={{
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        height: '100vh',
        backgroundColor: '#ecf0f1'
      }}>
        <div style={{ textAlign: 'center' }}>
          <div style={{
            width: '50px',
            height: '50px',
            border: '5px solid #3498db',
            borderTop: '5px solid transparent',
            borderRadius: '50%',
            animation: 'spin 1s linear infinite',
            margin: '0 auto 1rem'
          }} />
          <p style={{ color: '#7f8c8d', fontSize: '1.1rem' }}>
            🔐 Vérification de votre session...
          </p>
        </div>
        
        <style>{`
          @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
          }
        `}</style>
      </div>
    );
  }

  return <>{children}</>;
};

export default AuthProvider;
