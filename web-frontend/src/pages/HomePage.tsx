import { Link } from 'react-router-dom';
import { useStore } from '../context/useStore';
import { Button } from '../components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card';
import { NotebookPen, Shield, Zap, Users, FileText, Lock } from 'lucide-react';

const HomePage = () => {
  const isAuthenticated = useStore((state) => state.isAuthenticated);

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50 flex items-center justify-center p-4">
      <div className="max-w-4xl mx-auto text-center space-y-8">
        {/* Hero Section */}
        <div className="space-y-4">
          <h1 className="text-5xl font-bold text-gray-900 mb-4 flex items-center justify-center space-x-3">
            <NotebookPen className="h-16 w-16 text-blue-600" />
            <span>Notes Collaboratives</span>
          </h1>
          <p className="text-xl text-gray-600 max-w-2xl mx-auto">
            Créez, partagez et collaborez sur vos notes en temps réel.
            L'outil parfait pour le travail d'équipe et la gestion de projets.
          </p>
        </div>

        {/* Features Grid */}
        <div className="grid md:grid-cols-3 gap-6 my-12">
          <Card className="border-0 shadow-lg hover:shadow-xl transition-shadow">
            <CardHeader>
              <CardTitle className="flex items-center space-x-2 text-lg">
                <FileText className="h-6 w-6 text-blue-600" />
                <span>Édition Collaborative</span>
              </CardTitle>
            </CardHeader>
            <CardContent>
              <CardDescription className="text-base">
                Travaillez simultanément avec votre équipe sur les mêmes documents.
              </CardDescription>
            </CardContent>
          </Card>

          <Card className="border-0 shadow-lg hover:shadow-xl transition-shadow">
            <CardHeader>
              <CardTitle className="flex items-center space-x-2 text-lg">
                <Shield className="h-6 w-6 text-green-600" />
                <span>Sécurité Avancée</span>
              </CardTitle>
            </CardHeader>
            <CardContent>
              <CardDescription className="text-base">
                Vos données sont protégées par une authentification JWT sécurisée.
              </CardDescription>
            </CardContent>
          </Card>

          <Card className="border-0 shadow-lg hover:shadow-xl transition-shadow">
            <CardHeader>
              <CardTitle className="flex items-center space-x-2 text-lg">
                <Zap className="h-6 w-6 text-purple-600" />
                <span>Performance</span>
              </CardTitle>
            </CardHeader>
            <CardContent>
              <CardDescription className="text-base">
                Interface moderne et rapide développée avec React et TypeScript.
              </CardDescription>
            </CardContent>
          </Card>
        </div>

        {/* Action Buttons */}
        <div className="space-y-4">
          {isAuthenticated ? (
            <Link to="/notes">
              <Button size="lg" className="px-8 py-3 text-lg">
                <FileText className="h-5 w-5 mr-2" />
                Mes Notes
              </Button>
            </Link>
          ) : (
            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Link to="/login">
                <Button size="lg" variant="default" className="px-8 py-3 text-lg">
                  <Lock className="h-5 w-5 mr-2" />
                  Se connecter
                </Button>
              </Link>
              <Link to="/register">
                <Button size="lg" variant="outline" className="px-8 py-3 text-lg">
                  <Users className="h-5 w-5 mr-2" />
                  S'inscrire
                </Button>
              </Link>
            </div>
          )}
        </div>

        {/* Stats */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-8 mt-16 pt-8 border-t border-gray-200">
          <div>
            <div className="text-3xl font-bold text-blue-600 flex items-center justify-center">
              <FileText className="h-8 w-8" />
            </div>
            <div className="text-sm text-gray-600">Notes illimitées</div>
          </div>
          <div>
            <div className="text-3xl font-bold text-green-600 flex items-center justify-center">
              <Shield className="h-8 w-8" />
            </div>
            <div className="text-sm text-gray-600">Sécurité garantie</div>
          </div>
          <div>
            <div className="text-3xl font-bold text-purple-600 flex items-center justify-center">
              <Zap className="h-8 w-8" />
            </div>
            <div className="text-sm text-gray-600">Temps réel</div>
          </div>
          <div>
            <div className="text-3xl font-bold text-orange-600 flex items-center justify-center">
              <Users className="h-8 w-8" />
            </div>
            <div className="text-sm text-gray-600">Collaboration</div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default HomePage;
