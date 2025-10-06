import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { Card, CardContent, CardHeader, CardTitle } from '../components/ui/card';
import { Loader2, AlertCircle, Eye } from 'lucide-react';
import type { Note } from '../types';

const PublicNoteViewPage = () => {
  const { urlToken } = useParams<{ urlToken: string }>();
  const [note, setNote] = useState<Note | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (urlToken) {
      loadPublicNote();
    }
  }, [urlToken]);

  const loadPublicNote = async () => {
    try {
      setLoading(true);
      setError(null);

      // Appel direct à l'API publique sans authentification
      const response = await fetch(`${import.meta.env.VITE_API_URL || 'http://localhost:8080'}/api/v1/p/${urlToken}`);

      if (!response.ok) {
        if (response.status === 404) {
          throw new Error('Note non trouvée ou lien expiré');
        } else if (response.status === 403) {
          throw new Error('Accès refusé à cette note');
        } else {
          throw new Error(`Erreur serveur (${response.status})`);
        }
      }

      const noteData: Note = await response.json();
      setNote(noteData);
    } catch (error: any) {
      console.error('Erreur lors du chargement de la note publique:', error);
      setError(error.message || 'Erreur lors du chargement de la note');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <Loader2 className="h-8 w-8 animate-spin mx-auto mb-4" />
          <p className="text-gray-600">Chargement de la note...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <Card className="max-w-md w-full mx-4">
          <CardContent className="pt-6">
            <div className="text-center">
              <AlertCircle className="h-12 w-12 text-red-500 mx-auto mb-4" />
              <h2 className="text-xl font-semibold text-gray-900 mb-2">
                Note non accessible
              </h2>
              <p className="text-gray-600 mb-4">{error}</p>
              <p className="text-sm text-gray-500">
                Le lien que vous utilisez n'est plus valide ou a expiré.
              </p>
            </div>
          </CardContent>
        </Card>
      </div>
    );
  }

  if (!note) {
    return null;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-4xl mx-auto py-8 px-4">
        {/* Header */}
        <div className="mb-8">
          <div className="flex items-center space-x-3 mb-4">
            <Eye className="h-6 w-6 text-gray-600" />
            <h1 className="text-3xl font-bold text-gray-900">Note publique</h1>
          </div>
          <div className="flex items-center space-x-4 text-sm text-gray-600">
            <span>Partagée par {note.ownerEmail}</span>
            <span>•</span>
            <span>{new Date(note.createdAt).toLocaleDateString()}</span>
          </div>
        </div>

        {/* Note Content */}
        <Card>
          <CardHeader>
            <CardTitle className="text-2xl">{note.title}</CardTitle>
          </CardHeader>
          <CardContent>
            <div
              className="prose max-w-none"
              dangerouslySetInnerHTML={{
                __html: note.contentMd
                  .replace(/^### (.*$)/gim, '<h3>$1</h3>')
                  .replace(/^## (.*$)/gim, '<h2>$1</h2>')
                  .replace(/^# (.*$)/gim, '<h1>$1</h1>')
                  .replace(/\*\*(.*)\*\*/gim, '<strong>$1</strong>')
                  .replace(/\*(.*)\*/gim, '<em>$1</em>')
                  .replace(/!\[([^\]]*)]\(([^)]+)\)/gim, '<img alt="$1" src="$2" class="max-w-full h-auto" />')
                  .replace(/\[([^\]]*)]\(([^)]+)\)/gim, '<a href="$2" class="text-blue-600 hover:underline">$1</a>')
                  .replace(/\n/gim, '<br>')
              }}
            />
          </CardContent>
        </Card>

        {/* Footer */}
        <div className="mt-8 text-center">
          <p className="text-sm text-gray-500">
            Cette note est partagée publiquement. Pour créer vos propres notes,
            <a href="/" className="text-blue-600 hover:underline ml-1">
              connectez-vous à votre compte
            </a>
          </p>
        </div>
      </div>
    </div>
  );
};

export default PublicNoteViewPage;
