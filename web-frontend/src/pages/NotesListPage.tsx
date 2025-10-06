import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { useStore } from '../context/useStore';
import { Button } from '../components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card';
import { Badge } from '../components/ui/badge';
import { FileText, Plus, LogOut, BarChart3, Lock, Users, Edit3 } from 'lucide-react';

const NotesListPage = () => {
  const navigate = useNavigate();
  const { user, notes, setNotes, logout } = useStore();

  useEffect(() => {
    fetchNotes();
  }, []);

  const fetchNotes = async () => {
    try {
      // Simulation des données pour le moment
      // TODO: Remplacer par un vrai appel API
      setNotes([]);
    } catch (error: any) {
      toast.error('Erreur lors du chargement des notes');
    }
  };

  const handleLogout = () => {
    logout();
    toast.info('Déconnexion réussie');
    navigate('/');
  };

  const handleCreateNote = () => {
    // TODO: Implémenter la création de note
    toast.info('Fonctionnalité à venir');
  };

  return (
    <div className="space-y-6">
      {/* Header Section */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-gray-900 flex items-center space-x-2">
            <FileText className="h-8 w-8" />
            <span>Mes Notes</span>
          </h1>
          <p className="text-gray-600 mt-1">
            Bienvenue, {user?.username} ! Gérez vos notes collaboratives.
          </p>
        </div>

        <div className="flex flex-col sm:flex-row gap-3">
          <Button onClick={handleCreateNote} className="bg-blue-600 hover:bg-blue-700">
            <Plus className="h-4 w-4 mr-2" />
            Nouvelle Note
          </Button>
          <Button variant="outline" onClick={handleLogout}>
            <LogOut className="h-4 w-4 mr-2" />
            Déconnexion
          </Button>
        </div>
      </div>

      {/* Notes Grid */}
      {notes.length === 0 ? (
        <Card className="border-dashed border-2 border-gray-300">
          <CardContent className="flex flex-col items-center justify-center py-16">
            <FileText className="h-16 w-16 text-gray-400 mb-4" />
            <h3 className="text-xl font-semibold text-gray-900 mb-2">
              Aucune note pour le moment
            </h3>
            <p className="text-gray-600 text-center mb-6 max-w-md">
              Créez votre première note pour commencer à collaborer avec votre équipe.
            </p>
            <Button onClick={handleCreateNote} size="lg">
              <Plus className="h-4 w-4 mr-2" />
              Créer ma première note
            </Button>
          </CardContent>
        </Card>
      ) : (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {notes.map((note) => (
            <Card key={note.id} className="hover:shadow-lg transition-shadow cursor-pointer">
              <CardHeader className="pb-3">
                <div className="flex items-start justify-between">
                  <CardTitle className="text-lg line-clamp-2">
                    {note.title}
                  </CardTitle>
                  <Badge variant="secondary" className="ml-2">
                    {note.shared ? 'Partagée' : 'Privée'}
                  </Badge>
                </div>
              </CardHeader>
              <CardContent>
                <CardDescription className="line-clamp-3 mb-4">
                  {note.content}
                </CardDescription>
                <div className="flex items-center justify-between text-sm text-gray-500">
                  <span>
                    Modifiée le {new Date(note.updatedAt).toLocaleDateString()}
                  </span>
                  <Button variant="ghost" size="sm">
                    <Edit3 className="h-4 w-4 mr-1" />
                    Modifier
                  </Button>
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      )}

      {/* Quick Stats */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mt-8">
        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <BarChart3 className="h-8 w-8 text-blue-600" />
              <div>
                <p className="text-2xl font-bold text-blue-600">{notes.length}</p>
                <p className="text-sm text-gray-600">Notes totales</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <Lock className="h-8 w-8 text-green-600" />
              <div>
                <p className="text-2xl font-bold text-green-600">
                  {notes.filter(n => !n.shared).length}
                </p>
                <p className="text-sm text-gray-600">Notes privées</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <Users className="h-8 w-8 text-purple-600" />
              <div>
                <p className="text-2xl font-bold text-purple-600">
                  {notes.filter(n => n.shared).length}
                </p>
                <p className="text-sm text-gray-600">Notes partagées</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
};

export default NotesListPage;
