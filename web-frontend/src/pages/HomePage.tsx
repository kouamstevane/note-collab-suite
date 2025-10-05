import { Link } from 'react-router-dom';
import { useStore } from '../context/useStore';

const HomePage = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);

  return (
    <div style={{ padding: '2rem', textAlign: 'center' }}>
      <h1>🗒️ Gestion de Notes Collaboratives</h1>
      <p>Bienvenue sur l'application de gestion de notes collaboratives</p>
      
      <div style={{ marginTop: '2rem', display: 'flex', gap: '1rem', justifyContent: 'center' }}>
        {isAuthenticated ? (
          <Link to="/notes">
            <button style={{ padding: '0.75rem 1.5rem', fontSize: '1rem', cursor: 'pointer' }}>
              Mes Notes
            </button>
          </Link>
        ) : (
          <>
            <Link to="/login">
              <button style={{ padding: '0.75rem 1.5rem', fontSize: '1rem', cursor: 'pointer' }}>
                Se connecter
              </button>
            </Link>
            <Link to="/register">
              <button style={{ padding: '0.75rem 1.5rem', fontSize: '1rem', cursor: 'pointer' }}>
                S'inscrire
              </button>
            </Link>
          </>
        )}
      </div>
    </div>
  );
};

export default HomePage;
