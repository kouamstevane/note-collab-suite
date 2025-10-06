import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { useStore } from '../context/useStore';
import { notesService } from '../services/notes.service';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Card, CardContent, CardHeader, CardTitle } from '../components/ui/card';
import { ArrowLeft, Save, Eye, Edit3, Loader2 } from 'lucide-react';

const NoteEditPage = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { updateNote, addNote } = useStore();

  // État local
  const [title, setTitle] = useState('');
  const [contentMd, setContentMd] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [showPreview, setShowPreview] = useState(false);
  const [visibility, setVisibility] = useState<'PRIVATE' | 'SHARED' | 'PUBLIC'>('PRIVATE');
  const isEdit = !!id && id !== 'new';
  const noteId = isEdit ? parseInt(id) : null;

  /**
   * Charge la note si on est en mode édition
   */
  useEffect(() => {
    if (isEdit) {
      loadNote();
    } else {
      setLoading(false);
    }
  }, [isEdit]);

  const loadNote = async () => {
    try {
      setLoading(true);
      const noteData = await notesService.getNoteById(noteId!);
      setTitle(noteData.title);
      setContentMd(noteData.contentMd);
      setVisibility(noteData.visibility);
    } catch (error: any) {
      console.error('Erreur lors du chargement de la note:', error);
      toast.error('Erreur lors du chargement de la note');
      navigate('/notes');
    } finally {
      setLoading(false);
    }
  };

  /**
   * Validation des données
   */
  const validateForm = (): boolean => {
    if (!title.trim()) {
      toast.error('Le titre est obligatoire');
      return false;
    }

    if (title.length < 3) {
      toast.error('Le titre doit contenir au moins 3 caractères');
      return false;
    }

    if (!contentMd.trim()) {
      toast.error('Le contenu est obligatoire');
      return false;
    }

    if (contentMd.length > 50000) {
      toast.error('Le contenu ne peut pas dépasser 50 000 caractères');
      return false;
    }

    return true;
  };

  /**
   * Sauvegarde la note (création ou mise à jour)
   */
  const handleSave = async () => {
    if (!validateForm()) return;

    setSaving(true);
    try {
      const noteData = {
        title: title.trim(),
        contentMd: contentMd.trim(),
      };

      if (isEdit) {
        // Mise à jour
        const updatedNote = await notesService.updateNote(noteId!, noteData);
        updateNote(noteId!, updatedNote);
        toast.success('Note mise à jour avec succès !');
      } else {
        // Création
        const newNote = await notesService.createNote(noteData);
        addNote(newNote);
        toast.success('Note créée avec succès !');
        navigate(`/notes/${newNote.id}`);
      }
    } catch (error: any) {
      console.error('Erreur lors de la sauvegarde:', error);
      toast.error('Erreur lors de la sauvegarde de la note');
    } finally {
      setSaving(false);
    }
  };

  /**
   * Annule les modifications
   */
  const handleCancel = () => {
    navigate('/notes');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[400px]">
        <Loader2 className="h-8 w-8 animate-spin" />
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center space-x-4">
          <Button
            variant="ghost"
            size="sm"
            onClick={handleCancel}
          >
            <ArrowLeft className="h-4 w-4 mr-2" />
            Retour
          </Button>
          <h1 className="text-3xl font-bold">
            {isEdit ? 'Modifier la note' : 'Nouvelle note'}
          </h1>
        </div>

        <Button
          onClick={handleSave}
          disabled={saving}
          className="bg-blue-600 hover:bg-blue-700"
        >
          {saving ? (
            <Loader2 className="h-4 w-4 mr-2 animate-spin" />
          ) : (
            <Save className="h-4 w-4 mr-2" />
          )}
          {saving ? 'Sauvegarde...' : 'Sauvegarder'}
        </Button>
      </div>

      {/* Formulaire */}
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center justify-between">
            <span>Titre de la note</span>
            <span className={`px-2 py-1 rounded-full text-sm font-medium ${visibility === 'PRIVATE' ? 'bg-red-100 text-red-800' : visibility === 'SHARED' ? 'bg-yellow-100 text-yellow-800' : 'bg-green-100 text-green-800'}`}>
              {visibility === 'PRIVATE' ? 'Privée' : visibility === 'SHARED' ? 'Partagée' : 'Publique'}
            </span>
          </CardTitle>
        </CardHeader>
        <CardContent>
          {/* <div className="space-y-2"> */}
            {/* <Label htmlFor="title">Titre *</Label> */}
            <Input
              id="title"
              type="text"
              placeholder="Mon titre de note..."
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              disabled={saving}
              maxLength={255}
            />
          {/* </div> */}
        </CardContent>
      </Card>

      {/* Éditeur Markdown avec prévisualisation */}
      <Card>
        <CardHeader>
          <CardTitle>Contenu de la note</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="p-4">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-lg font-medium"></h3>
              <Button variant="outline" size="sm" onClick={() => setShowPreview(!showPreview)}>
                {showPreview ? (
                  <>
                    <Edit3 className="h-4 w-4 mr-2" />
                    Éditer
                  </>
                ) : (
                  <>
                    <Eye className="h-4 w-4 mr-2" />
                    Prévisualiser
                  </>
                )}
              </Button>
            </div>

            {showPreview ? (
              <div className="border rounded-md p-4 min-h-[400px] prose max-w-none">
                {contentMd ? (
                  <div dangerouslySetInnerHTML={{
                    __html: contentMd
                      .replace(/^### (.*$)/gim, '<h3>$1</h3>')
                      .replace(/^## (.*$)/gim, '<h2>$1</h2>')
                      .replace(/^# (.*$)/gim, '<h1>$1</h1>')
                      .replace(/\*\*(.*)\*\*/gim, '<strong>$1</strong>')
                      .replace(/\*(.*)\*/gim, '<em>$1</em>')
                      .replace(/!\[([^\]]*)]\(([^)]+)\)/gim, '<img alt="$1" src="$2" class="max-w-full h-auto" />')
                      .replace(/\[([^\]]*)]\(([^)]+)\)/gim, '<a href="$2" class="text-blue-600 hover:underline">$1</a>')
                      .replace(/\n/gim, '<br>')
                  }} />
                ) : (
                  <p className="text-gray-500 italic">Aucun contenu à prévisualiser...</p>
                )}
              </div>
            ) : (
              <div>
                <textarea
                  id="content"
                  placeholder="Écrivez votre note en Markdown..."
                  value={contentMd}
                  onChange={(e) => setContentMd(e.target.value)}
                  disabled={saving}
                  className="w-full h-96 p-4 border rounded-md resize-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 bg-transparent"
                  maxLength={50000}
                />
                <div className="text-sm text-gray-500 text-right mt-2">
                  {contentMd.length}/50 000 caractères
                </div>
              </div>
            )}
          </div>
        </CardContent>
      </Card>

      {/* Actions */}
      <div className="flex justify-end space-x-4">
        <Button variant="outline" onClick={handleCancel} disabled={saving}>
          Annuler
        </Button>
        <Button
          onClick={handleSave}
          disabled={saving}
          className="bg-blue-600 hover:bg-blue-700"
        >
          {saving ? (
            <Loader2 className="h-4 w-4 mr-2 animate-spin" />
          ) : (
            <Save className="h-4 w-4 mr-2" />
          )}
          {saving ? 'Sauvegarde...' : 'Sauvegarder'}
        </Button>
      </div>
    </div>
  );
};

export default NoteEditPage;
