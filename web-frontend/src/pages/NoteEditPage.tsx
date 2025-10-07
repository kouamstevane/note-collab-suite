import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { useStore } from '../context/useStore';
import { notesService } from '../services/notes.service';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Card, CardContent, CardHeader, CardTitle } from '../components/ui/card';
import { TagInput } from '../components/TagInput';
import { ArrowLeft, Save, Eye, Edit3, Loader2, Share2, Copy, Trash2 } from 'lucide-react';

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
  const [shareEmail, setShareEmail] = useState('');
  const [publicLink, setPublicLink] = useState('');
  const [sharing, setSharing] = useState(false);
  const [sharedWith, setSharedWith] = useState<string[]>([]); // Liste des emails partagés
  const [tags, setTags] = useState<string[]>([]); // Tags de la note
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
      setTags(noteData.tags.map(tag => tag.label));

      // Charger les utilisateurs partagés
      try {
        const sharedUsers = await notesService.getSharedUsers(noteId!);
        setSharedWith(sharedUsers);
      } catch (error) {
        console.error('Erreur lors du chargement des utilisateurs partagés:', error);
      }

      // Charger le lien public s'il existe
      try {
        const linkData = await notesService.getPublicLink(noteId!);
        if (linkData) {
          setPublicLink(linkData.url);
        }
      } catch (error) {
        console.error('Erreur lors du chargement du lien public:', error);
      }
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
        tagLabels: tags,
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

  /**
   * Partage la note avec un utilisateur
   */
  const handleShareNote = async () => {
    if (!shareEmail.trim()) {
      toast.error('Veuillez saisir une adresse email');
      return;
    }

    if (!isEdit || !noteId) {
      toast.error('Vous devez d\'abord sauvegarder la note');
      return;
    }

    setSharing(true);
    try {
      await notesService.shareNote(noteId, shareEmail.trim(), 'READ');
      toast.success(`Note partagée avec ${shareEmail}`);
      // Ajouter l'email à la liste des partages
      setSharedWith(prev => [...prev, shareEmail.trim()]);
      setShareEmail('');
    } catch (error: any) {
      console.error('Erreur lors du partage:', error);
      console.error('Détails de l\'erreur:', error.response?.data);
      
      // Message d'erreur plus détaillé
      const errorMessage = error.response?.data?.message 
        || error.response?.data?.error
        || error.message
        || 'Erreur lors du partage de la note';
      
      toast.error(errorMessage);
    } finally {
      setSharing(false);
    }
  };

  /**
   * Révoque un partage avec un utilisateur
   */
  const handleRevokeShare = async (email: string) => {
    if (!isEdit || !noteId) return;

    setSharing(true);
    try {
      await notesService.revokeShare(noteId, email);
      toast.success(`Partage révoqué avec ${email}`);
      // Retirer l'email de la liste
      setSharedWith(prev => prev.filter(e => e !== email));
    } catch (error: any) {
      console.error('Erreur lors de la révocation:', error);
      toast.error('Erreur lors de la révocation du partage');
    } finally {
      setSharing(false);
    }
  };

  /**
   * Génère un lien public pour la note
   */
  const handleGeneratePublicLink = async () => {
    if (!isEdit || !noteId) {
      toast.error('Vous devez d\'abord sauvegarder la note');
      return;
    }

    setSharing(true);
    try {
      const result = await notesService.generatePublicLink(noteId);
      setPublicLink(result.url);
      toast.success('Lien public généré avec succès');
    } catch (error: any) {
      console.error('Erreur lors de la génération du lien public:', error);
      toast.error('Erreur lors de la génération du lien public');
    } finally {
      setSharing(false);
    }
  };

  /**
   * Copie le lien public dans le presse-papiers
   */
  const handleCopyPublicLink = async () => {
    try {
      await navigator.clipboard.writeText(publicLink);
      toast.success('Lien copié dans le presse-papiers');
    } catch (error) {
      toast.error('Erreur lors de la copie du lien');
    }
  };

  /**
   * Révoque le lien public
   */
  const handleRevokePublicLink = async () => {
    if (!isEdit || !noteId) {
      toast.error('Vous devez d\'abord sauvegarder la note');
      return;
    }

    setSharing(true);
    try {
      await notesService.revokePublicLink(noteId);
      setPublicLink('');
      toast.success('Lien public révoqué');
    } catch (error: any) {
      console.error('Erreur lors de la révocation du lien public:', error);
      toast.error('Erreur lors de la révocation du lien public');
    } finally {
      setSharing(false);
    }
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

      {/* Tags */}
      <Card>
        <CardHeader>
          <CardTitle>Tags</CardTitle>
        </CardHeader>
        <CardContent>
          <TagInput
            selectedTags={tags}
            onChange={setTags}
            disabled={saving}
          />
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
              <h3 className="text-lg font-medium">Contenu de la note</h3>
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

      {/* Section de partage */}
      {isEdit && (
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center space-x-2">
              <Share2 className="h-5 w-5" />
              <span>Partage de la note</span>
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-6">
            {/* Partage avec utilisateur */}
            <div>
              <h4 className="text-sm font-medium mb-3">Partager avec un utilisateur</h4>
              <div className="flex space-x-2">
                <Input
                  type="email"
                  placeholder="Adresse email..."
                  value={shareEmail}
                  onChange={(e) => setShareEmail(e.target.value)}
                  disabled={sharing}
                  className="flex-1"
                />
                <Button
                  onClick={handleShareNote}
                  disabled={sharing || !shareEmail.trim()}
                  className="px-4"
                >
                  {sharing ? (
                    <Loader2 className="h-4 w-4 animate-spin" />
                  ) : (
                    <Share2 className="h-4 w-4" />
                  )}
                </Button>
              </div>
              <p className="text-sm text-gray-500 mt-1">
                L'utilisateur recevra un accès en lecture seule à cette note.
              </p>

              {/* Liste des utilisateurs avec qui la note est partagée */}
              {sharedWith.length > 0 && (
                <div className="mt-4 space-y-2">
                  <h5 className="text-sm font-medium text-gray-700">
                    Partagée avec ({sharedWith.length}) :
                  </h5>
                  {sharedWith.map((email) => (
                    <div
                      key={email}
                      className="flex items-center justify-between p-2 bg-blue-50 border border-blue-200 rounded-md"
                    >
                      <span className="text-sm text-gray-700">{email}</span>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => handleRevokeShare(email)}
                        disabled={sharing}
                        className="text-red-600 hover:text-red-700 hover:bg-red-50"
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Lien public */}
            <div>
              <h4 className="text-sm font-medium mb-3">Lien public</h4>
              {publicLink ? (
                <div className="space-y-3">
                  <div className="flex items-center space-x-2 p-3 bg-gray-50 rounded-md">
                    <Input
                      value={publicLink}
                      readOnly
                      className="flex-1 font-mono text-sm"
                    />
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={handleCopyPublicLink}
                      className="px-3"
                    >
                      <Copy className="h-4 w-4" />
                    </Button>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={handleRevokePublicLink}
                      disabled={sharing}
                      className="px-3 text-red-600 hover:text-red-700"
                    >
                      <Trash2 className="h-4 w-4" />
                    </Button>
                  </div>
                  <p className="text-sm text-gray-500">
                    Toute personne disposant de ce lien pourra consulter cette note sans authentification.
                  </p>
                </div>
              ) : (
                <div className="flex items-center justify-between p-3 border-2 border-dashed border-gray-300 rounded-md">
                  <p className="text-sm text-gray-500">
                    Aucun lien public généré pour cette note.
                  </p>
                  <Button
                    onClick={handleGeneratePublicLink}
                    disabled={sharing}
                    variant="outline"
                    className="ml-4"
                  >
                    {sharing ? (
                      <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                    ) : (
                      <Share2 className="h-4 w-4 mr-2" />
                    )}
                    Générer un lien public
                  </Button>
                </div>
              )}
            </div>
          </CardContent>
        </Card>
      )}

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
