import { Link, useNavigate } from 'react-router-dom';
import { useStore } from '../../context/useStore';
import { toast } from 'react-toastify';
import { Button } from '../ui/button';
import { NotebookPen, LogOut, User, FileText } from 'lucide-react';
import ConfirmationDialog from '../ui/confirmation-dialog';
import { useState } from 'react';

const Header = () => {
  const navigate = useNavigate();
  const { user, logout } = useStore();

  const [showLogoutDialog, setShowLogoutDialog] = useState(false);

  const handleLogoutClick = () => {
    setShowLogoutDialog(true);
  };

  const handleLogoutConfirm = () => {
    logout();
    toast.info('Déconnexion réussie');
    navigate('/login');
    setShowLogoutDialog(false);
  };

  return (
    <header className="bg-slate-800 text-white shadow-lg">
      <div className="container mx-auto px-4 py-4 flex items-center justify-between">
        {/* Logo et titre */}
        <div className="flex items-center space-x-4">
          <Link
            to="/notes"
            className="text-xl font-bold text-white hover:text-blue-300 transition-colors flex items-center space-x-2"
          >
            <NotebookPen className="h-8 w-8" />
            <span>Notes Collab</span>
          </Link>
        </div>

        {/* Navigation */}
        <nav className="flex items-center space-x-6">
          <Link
            to="/notes"
            className="text-white hover:text-blue-300 transition-colors flex items-center space-x-1"
          >
            <FileText className="h-4 w-4" />
            <span>Mes Notes</span>
          </Link>

          {/* Info utilisateur */}
          <div className="flex items-center space-x-4 border-l border-slate-600 pl-4">
            <div className="text-sm text-slate-300 flex items-center space-x-1">
              <User className="h-4 w-4" />
              <span>{user?.username || 'Utilisateur'}</span>
            </div>

            <Button
              onClick={handleLogoutClick}
              variant="destructive"
              size="sm"
              className="bg-red-600 hover:bg-red-700"
            >
              <LogOut className="h-4 w-4 mr-1" />
              Déconnexion
            </Button>
          </div>
        </nav>
      </div>

      <ConfirmationDialog
        isOpen={showLogoutDialog}
        onClose={() => setShowLogoutDialog(false)}
        onConfirm={handleLogoutConfirm}
        title="Confirmer la déconnexion"
        description="Êtes-vous sûr de vouloir vous déconnecter ? Vous perdrez l'accès à vos notes actuelles."
        confirmText="Se déconnecter"
        cancelText="Annuler"
        variant="destructive"
      />
    </header>
  );
};

export default Header;
