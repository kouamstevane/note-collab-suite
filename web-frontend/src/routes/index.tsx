import { createBrowserRouter, Navigate, Outlet } from 'react-router-dom';
import { useStore } from '../context/useStore';

// Layout
import MainLayout from '../components/layout/MainLayout.tsx';

// Pages publiques (sans layout)
import HomePage from '../pages/HomePage.tsx';
import LoginPage from '../pages/LoginPage.tsx';
import RegisterPage from '../pages/RegisterPage.tsx';
import PublicNoteViewPage from '../pages/PublicNoteViewPage.tsx';

// Pages privées (avec layout)
import NotesListPage from '../pages/NotesListPage.tsx';
import NoteEditPage from '../pages/NoteEditPage.tsx';

/**
 * PrivateRoute - Protège les routes qui nécessitent une authentification
 * 
 * Sécurité multi-niveaux :
 * 1. Vérifie l'état isAuthenticated du store Zustand
 * 2. Vérifie la présence du token dans localStorage
 * 3. Si l'une des vérifications échoue, redirige vers /login
 * 
 * Utilise Outlet pour permettre les routes imbriquées
 */
const PrivateRoute = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);
  const token = localStorage.getItem('token');
  
  // Double vérification : état du store ET présence du token
  const isAuthorized = isAuthenticated && token;
  
  if (!isAuthorized) {
    // Si pas authentifié, nettoyer le store et rediriger
    const logout = useStore.getState().logout;
    logout();
    return <Navigate to="/login" replace />;
  }
  
  return <Outlet />;
};

/**
 * PublicRoute - Redirige les utilisateurs connectés vers /notes
 * Utilise Outlet pour permettre les routes imbriquées
 */
const PublicRoute = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);
  
  return !isAuthenticated ? <Outlet /> : <Navigate to="/notes" replace />;
};

/**
 * Configuration du router avec routes imbriquées (nested routes)
 * 
 * Structure :
 * - Routes publiques (sans layout) : /, /login, /register, /p/:url_token
 * - Routes privées (avec MainLayout) : /notes, /notes/:id
 */
export const router = createBrowserRouter([
  // ===== ROUTES PUBLIQUES (sans layout) =====
  {
    path: '/',
    element: <HomePage />,
  },
  {
    element: <PublicRoute />, // Route wrapper pour redirection
    children: [
      {
        path: '/login',
        element: <LoginPage />,
      },
      {
        path: '/register',
        element: <RegisterPage />,
      },
    ],
  },
  {
    path: '/p/:url_token',
    element: <PublicNoteViewPage />,
  },

  // ===== ROUTES PRIVÉES (avec MainLayout) - Routes imbriquées =====
  {
    element: <PrivateRoute />, // Protection auth
    children: [
      {
        element: <MainLayout />, // Layout parent avec Header + Outlet
        children: [
          {
            path: '/notes',
            element: <NotesListPage />,
          },
          {
            path: '/notes/new',
            element: <NoteEditPage />,
          },
          {
            path: '/notes/:id',
            element: <NoteEditPage />,
          },
        ],
      },
    ],
  },

  // ===== ROUTE 404 =====
  {
    path: '*',
    element: <Navigate to="/" replace />,
  },
]);

export default router;
