import { Outlet } from 'react-router-dom';
import Header from './Header';

/**
 * MainLayout - Layout principal de l'application
 * 
 * Ce composant utilise l'Outlet de react-router-dom pour afficher
 * les routes enfants (nested routes). Toutes les pages qui utilisent
 * ce layout auront automatiquement le Header en haut.
 */
const MainLayout = () => {
  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      {/* Header de navigation */}
      <Header />
      
      {/* Contenu principal - Outlet affiche les routes enfants */}
      <main style={{ 
        flex: 1, 
        padding: '2rem',
        backgroundColor: '#ecf0f1'
      }}>
        <Outlet />
      </main>
      
      {/* Footer optionnel */}
      <footer style={{
        backgroundColor: '#34495e',
        color: 'white',
        padding: '1rem',
        textAlign: 'center',
        fontSize: '0.9rem'
      }}>
        © 2025 Notes Collaboratives - CBX Group
      </footer>
    </div>
  );
};

export default MainLayout;
