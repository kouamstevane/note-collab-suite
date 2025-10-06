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
    <div className="min-h-screen bg-slate-50 flex flex-col">
      {/* Header de navigation */}
      <Header />

      {/* Contenu principal - Outlet affiche les routes enfants */}
      <main className="flex-1 p-6 bg-slate-50">
        <div className="container mx-auto max-w-7xl">
          <Outlet />
        </div>
      </main>

      {/* Footer optionnel */}
      <footer className="bg-slate-800 text-white text-center py-4 text-sm">
        © 2025 Notes Collaboratives - CBX Group
      </footer>
    </div>
  );
};

export default MainLayout;
