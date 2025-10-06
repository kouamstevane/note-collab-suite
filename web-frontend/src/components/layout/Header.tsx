import { Link, useNavigate } from 'react-router-dom';
import { useStore } from '../../context/useStore';
import { toast } from 'react-toastify';

const Header = () => {
  const navigate = useNavigate();
  const { user, logout } = useStore();

  const handleLogout = () => {
    logout();
    toast.info('Déconnexion réussie');
    navigate('/login');
  };

  return (
    <header style={{
      backgroundColor: '#2c3e50',
      color: 'white',
      padding: '1rem 2rem',
      display: 'flex',
      justifyContent: 'space-between',
      alignItems: 'center',
      boxShadow: '0 2px 4px rgba(0,0,0,0.1)'
    }}>
      {/* Logo et titre */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
        <Link to="/notes" style={{ color: 'white', textDecoration: 'none', fontSize: '1.5rem' }}>
          🗒️ <strong>Notes Collab</strong>
        </Link>
      </div>

      {/* Navigation */}
      <nav style={{ display: 'flex', gap: '1.5rem', alignItems: 'center' }}>
        <Link 
          to="/notes" 
          style={{ 
            color: 'white', 
            textDecoration: 'none',
            padding: '0.5rem 1rem',
            borderRadius: '4px',
            transition: 'background-color 0.2s'
          }}
        >
          📝 Mes Notes
        </Link>

        {/* Info utilisateur */}
        <div style={{ 
          display: 'flex', 
          alignItems: 'center', 
          gap: '1rem',
          borderLeft: '1px solid #34495e',
          paddingLeft: '1rem'
        }}>
          <span style={{ color: '#ecf0f1' }}>
            👤 {user?.username || 'Utilisateur'}
          </span>
          
          <button 
            onClick={handleLogout}
            style={{
              backgroundColor: '#e74c3c',
              color: 'white',
              border: 'none',
              padding: '0.5rem 1rem',
              borderRadius: '4px',
              cursor: 'pointer',
              transition: 'background-color 0.2s'
            }}
            onMouseOver={(e) => e.currentTarget.style.backgroundColor = '#c0392b'}
            onMouseOut={(e) => e.currentTarget.style.backgroundColor = '#e74c3c'}
          >
            🚪 Déconnexion
          </button>
        </div>
      </nav>
    </header>
  );
};

export default Header;
