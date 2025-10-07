import { useState, useEffect, useCallback } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { toast } from 'react-toastify';
import { useStore } from '../context/useStore';
import { notesService, type GetNotesParams } from '../services/notes.service';
import { tagsService } from '../services/tags.service';
import { Button } from '../components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card';
import { Badge } from '../components/ui/badge';
import { Input } from '../components/ui/input';
import { NotesListSkeleton } from '../components/ui/skeleton';
import { EmptyState } from '../components/ui/empty-state';
import { 
  FileText, 
  Plus, 
  BarChart3, 
  Lock, 
  Users, 
  Edit3, 
  Search,
  X,
  Globe,
  Tag as TagIcon
} from 'lucide-react';
import type { Note, Tag } from '../types';

type VisibilityFilter = 'ALL' | 'PRIVATE' | 'SHARED' | 'PUBLIC';

const NotesListPage = () => {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const { user, setNotes } = useStore();

  // État local
  const [notes, setLocalNotes] = useState<Note[]>([]);
  const [sharedWithMeNotes, setSharedWithMeNotes] = useState<Note[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadingShared, setLoadingShared] = useState(true);
  const [searchQuery, setSearchQuery] = useState(searchParams.get('query') || '');
  const [tagFilter, setTagFilter] = useState(searchParams.get('tag') || '');
  const [availableTags, setAvailableTags] = useState<Tag[]>([]);
  const [visibilityFilter, setVisibilityFilter] = useState<VisibilityFilter>(
    (searchParams.get('visibility') as VisibilityFilter) || 'ALL'
  );
  const [totalNotes, setTotalNotes] = useState(0);
  const [currentPage, setCurrentPage] = useState(
    parseInt(searchParams.get('page') || '0')
  );

  /**
   * Récupère les tags disponibles
   */
  const fetchTags = useCallback(async () => {
    try {
      const tags = await tagsService.getMyTags();
      setAvailableTags(tags);
    } catch (error: any) {
      console.error('Error fetching tags:', error);
    }
  }, []);

  /**
   * Récupère les notes avec les filtres actuels
   */
  const fetchNotes = useCallback(async () => {
    setLoading(true);
    try {
      const params: GetNotesParams = {
        page: currentPage,
        size: 12,
      };

      // Ajouter la recherche si présente
      if (searchQuery.trim()) {
        params.query = searchQuery.trim();
      }

      // Ajouter le filtre par tag
      if (tagFilter.trim()) {
        params.tag = tagFilter.trim();
      }

      // Ajouter le filtre de visibilité
      if (visibilityFilter !== 'ALL') {
        params.visibility = visibilityFilter as 'PRIVATE' | 'SHARED' | 'PUBLIC';
      }

      const response = await notesService.getNotes(params);
      setLocalNotes(response.content);
      setTotalNotes(response.totalElements);
      setNotes(response.content); // Sync avec le store global
    } catch (error: any) {
      console.error('Error fetching notes:', error);
      toast.error('Erreur lors du chargement des notes');
      setLocalNotes([]);
    } finally {
      setLoading(false);
    }
  }, [searchQuery, tagFilter, visibilityFilter, currentPage, setNotes]);

  /**
   * Récupère les notes partagées avec moi
   */
  const fetchSharedWithMeNotes = useCallback(async () => {
    setLoadingShared(true);
    try {
      const sharedNotes = await notesService.getSharedWithMeNotes();
      setSharedWithMeNotes(sharedNotes);
    } catch (error: any) {
      console.error('Error fetching shared notes:', error);
      toast.error('Erreur lors du chargement des notes partagées');
      setSharedWithMeNotes([]);
    } finally {
      setLoadingShared(false);
    }
  }, []);

  /**
   * Met à jour les paramètres URL quand les filtres changent
   */
  useEffect(() => {
    const params: Record<string, string> = {};
    
    if (searchQuery) params.query = searchQuery;
    if (tagFilter) params.tag = tagFilter;
    if (visibilityFilter !== 'ALL') params.visibility = visibilityFilter;
    if (currentPage > 0) params.page = currentPage.toString();

    setSearchParams(params);
  }, [searchQuery, tagFilter, visibilityFilter, currentPage, setSearchParams]);

  /**
   * Charge les notes et tags au montage
   */
  useEffect(() => {
    fetchTags();
  }, [fetchTags]);

  /**
   * Charge les notes quand les filtres changent
   */
  useEffect(() => {
    fetchNotes();
    fetchSharedWithMeNotes();
  }, [fetchNotes, fetchSharedWithMeNotes]);

  /**
   * Gestion des actions
   */
  const handleCreateNote = () => {
    navigate('/notes/new');
  };

  const handleEditNote = (noteId: number) => {
    navigate(`/notes/${noteId}`);
  };

  const handleClearSearch = () => {
    setSearchQuery('');
    setCurrentPage(0);
  };

  const handleTagFilter = (tag: string) => {
    setTagFilter(tag === tagFilter ? '' : tag);
    setCurrentPage(0);
  };

  const handleVisibilityChange = (filter: VisibilityFilter) => {
    setVisibilityFilter(filter);
    setCurrentPage(0);
  };

  /**
   * Détermine le type d'empty state à afficher
   */
  const getEmptyStateType = () => {
    if (searchQuery || tagFilter || visibilityFilter !== 'ALL') {
      return 'no-filter-results';
    }
    return 'no-notes';
  };

  return (
    <div className="space-y-6">
      {/* Notes partagées avec moi */}
      {!loadingShared && sharedWithMeNotes.length > 0 && (
        <>
          <div className="flex items-center space-x-2">
            <Users className="h-6 w-6 text-blue-600" />
            <h2 className="text-2xl font-bold text-gray-900">
              Notes partagées avec moi ({sharedWithMeNotes.length})
            </h2>
          </div>

          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {sharedWithMeNotes.map((note) => (
              <Card
                key={note.id}
                className="hover:shadow-lg transition-shadow cursor-pointer border-blue-200 bg-blue-50/30"
                onClick={() => handleEditNote(note.id)}
              >
                <CardHeader className="pb-3">
                  <div className="flex items-start justify-between">
                    <CardTitle className="text-lg line-clamp-2">
                      {note.title}
                    </CardTitle>
                    <Badge variant="secondary" className="ml-2 flex-shrink-0 bg-blue-100 text-blue-700">
                      <Users className="h-3 w-3 mr-1" />
                      Partagée
                    </Badge>
                  </div>
                  <p className="text-xs text-gray-600 mt-1">
                    Par {note.ownerEmail}
                  </p>
                </CardHeader>
                <CardContent>
                  <CardDescription className="line-clamp-3 mb-4">
                    {note.contentMd || 'Aucun contenu'}
                  </CardDescription>
                  
                  {/* Tags */}
                  {note.tags && note.tags.length > 0 && (
                    <div className="flex flex-wrap gap-1 mb-3">
                      {note.tags.slice(0, 3).map((tag) => (
                        <Badge
                          key={tag.id}
                          variant="outline"
                          className="text-xs bg-blue-50 text-blue-700 border-blue-200"
                        >
                          <TagIcon className="h-3 w-3 mr-1" />
                          {tag.label}
                        </Badge>
                      ))}
                      {note.tags.length > 3 && (
                        <Badge variant="outline" className="text-xs">
                          +{note.tags.length - 3}
                        </Badge>
                      )}
                    </div>
                  )}

                  <div className="flex items-center justify-between text-sm text-gray-500">
                    <span>
                      {new Date(note.updatedAt).toLocaleDateString('fr-FR')}
                    </span>
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={(e) => {
                        e.stopPropagation();
                        handleEditNote(note.id);
                      }}
                    >
                      <Edit3 className="h-4 w-4 mr-1" />
                      Voir
                    </Button>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </>
      )}

      {/* Header Section */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-gray-900 flex items-center space-x-2">
            <FileText className="h-8 w-8" />
            <span>Mes Notes</span>
          </h1>
          <p className="text-gray-600 mt-1">
            Bienvenue, {user?.username} !vous avez {totalNotes} note{totalNotes > 1 ? 's' : ''} au total.
          </p>
        </div>

        <Button onClick={handleCreateNote} className="bg-blue-600 hover:bg-blue-700">
          <Plus className="h-4 w-4 mr-2" />
          Nouvelle Note
        </Button>
      </div>

      {/* Search and Filters */}
      <Card>
        <CardContent className="p-6">
          {/* Search Bar */}
          <div className="relative mb-4">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-gray-400" />
            <Input
              type="text"
              placeholder="Rechercher par titre..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="pl-10 pr-10"
            />
            {searchQuery && (
              <button
                onClick={handleClearSearch}
                className="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-gray-600"
              >
                <X className="h-5 w-5" />
              </button>
            )}
          </div>

          {/* Visibility Filters */}
          <div className="space-y-3">
            <div>
              <p className="text-sm font-medium text-gray-700 mb-2">Visibilité</p>
              <div className="flex flex-wrap gap-2">
                <Button
                  variant={visibilityFilter === 'ALL' ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => handleVisibilityChange('ALL')}
                >
                  <FileText className="h-4 w-4 mr-2" />
                  Toutes
                </Button>
                <Button
                  variant={visibilityFilter === 'PRIVATE' ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => handleVisibilityChange('PRIVATE')}
                >
                  <Lock className="h-4 w-4 mr-2" />
                  Privées
                </Button>
                <Button
                  variant={visibilityFilter === 'SHARED' ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => handleVisibilityChange('SHARED')}
                >
                  <Users className="h-4 w-4 mr-2" />
                  Partagées
                </Button>
                <Button
                  variant={visibilityFilter === 'PUBLIC' ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => handleVisibilityChange('PUBLIC')}
                >
                  <Globe className="h-4 w-4 mr-2" />
                  Publiques
                </Button>
              </div>
            </div>

            {/* Tag Filters */}
            {availableTags.length > 0 && (
              <div>
                <p className="text-sm font-medium text-gray-700 mb-2">Filtrer par tag</p>
                <div className="flex flex-wrap gap-2">
                  {availableTags.map((tag) => (
                    <Button
                      key={tag.id}
                      variant={tagFilter === tag.label ? 'default' : 'outline'}
                      size="sm"
                      onClick={() => handleTagFilter(tag.label)}
                      className="text-xs"
                    >
                      <TagIcon className="h-3 w-3 mr-1" />
                      {tag.label}
                      {tag.usageCount && tag.usageCount > 0 && (
                        <span className="ml-1 text-xs opacity-70">({tag.usageCount})</span>
                      )}
                    </Button>
                  ))}
                </div>
              </div>
            )}
          </div>
        </CardContent>
      </Card>

      {/* Loading State */}
      {loading && <NotesListSkeleton count={6} />}

      {/* Empty State */}
      {!loading && notes.length === 0 && (
        <EmptyState
          type={getEmptyStateType()}
          action={
            <Button onClick={handleCreateNote} size="lg">
              <Plus className="h-4 w-4 mr-2" />
              Créer ma première note
            </Button>
          }
        />
      )}

      {/* Notes Grid */}
      {!loading && notes.length > 0 && (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {notes.map((note) => (
            <Card
              key={note.id}
              className="hover:shadow-lg transition-shadow cursor-pointer"
              onClick={() => handleEditNote(note.id)}
            >
              <CardHeader className="pb-3">
                <div className="flex items-start justify-between">
                  <CardTitle className="text-lg line-clamp-2">
                    {note.title}
                  </CardTitle>
                  <Badge 
                    variant="secondary" 
                    className={`ml-2 flex-shrink-0 ${
                      note.visibility === 'PRIVATE' ? 'bg-gray-100 text-gray-700' :
                      note.visibility === 'SHARED' ? 'bg-blue-100 text-blue-700' :
                      'bg-green-100 text-green-700'
                    }`}
                  >
                    {note.visibility === 'PRIVATE' && (
                      <>
                        <Lock className="h-3 w-3 mr-1" />
                        Privée
                      </>
                    )}
                    {note.visibility === 'SHARED' && (
                      <>
                        <Users className="h-3 w-3 mr-1" />
                        Partagée
                      </>
                    )}
                    {note.visibility === 'PUBLIC' && (
                      <>
                        <Globe className="h-3 w-3 mr-1" />
                        Publique
                      </>
                    )}
                  </Badge>
                </div>
              </CardHeader>
              <CardContent>
                <CardDescription className="line-clamp-3 mb-4">
                  {note.contentMd || 'Aucun contenu'}
                </CardDescription>
                
                {/* Tags */}
                {note.tags && note.tags.length > 0 && (
                  <div className="flex flex-wrap gap-1 mb-3">
                    {note.tags.slice(0, 3).map((tag) => (
                      <Badge
                        key={tag.id}
                        variant="outline"
                        className="text-xs bg-blue-50 text-blue-700 border-blue-200"
                      >
                        <TagIcon className="h-3 w-3 mr-1" />
                        {tag.label}
                      </Badge>
                    ))}
                    {note.tags.length > 3 && (
                      <Badge variant="outline" className="text-xs">
                        +{note.tags.length - 3}
                      </Badge>
                    )}
                  </div>
                )}

                <div className="flex items-center justify-between text-sm text-gray-500">
                  <span>
                    {new Date(note.updatedAt).toLocaleDateString('fr-FR')}
                  </span>
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={(e) => {
                      e.stopPropagation();
                      handleEditNote(note.id);
                    }}
                  >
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
      {!loading && notes.length > 0 && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mt-8">
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center space-x-2">
                <BarChart3 className="h-8 w-8 text-blue-600" />
                <div>
                  <p className="text-2xl font-bold text-blue-600">{totalNotes}</p>
                  <p className="text-sm text-gray-600">Notes totales</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <div className="flex items-center space-x-2">
                <Lock className="h-8 w-8 text-gray-600" />
                <div>
                  <p className="text-2xl font-bold text-gray-600">
                    {notes.filter((n) => n.visibility === 'PRIVATE').length}
                  </p>
                  <p className="text-sm text-gray-600">Notes privées</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <div className="flex items-center space-x-2">
                <Users className="h-8 w-8 text-blue-600" />
                <div>
                  <p className="text-2xl font-bold text-blue-600">
                    {notes.filter((n) => n.visibility === 'SHARED').length}
                  </p>
                  <p className="text-sm text-gray-600">Notes partagées</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <div className="flex items-center space-x-2">
                <Globe className="h-8 w-8 text-green-600" />
                <div>
                  <p className="text-2xl font-bold text-green-600">
                    {notes.filter((n) => n.visibility === 'PUBLIC').length}
                  </p>
                  <p className="text-sm text-gray-600">Notes publiques</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
};

export default NotesListPage;
