import { useState, useEffect } from 'react';
import type { KeyboardEvent } from 'react';
import { X, Tag as TagIcon } from 'lucide-react';
import { Badge } from './ui/badge';
import { Input } from './ui/input';
import { tagsService } from '../services/tags.service';
import type { Tag } from '../types';

interface TagInputProps {
  selectedTags: string[];
  onChange: (tags: string[]) => void;
  disabled?: boolean;
}

/**
 * Composant pour la saisie et la gestion des tags
 * Permet de :
 * - Afficher les tags sélectionnés
 * - Ajouter de nouveaux tags
 * - Supprimer des tags
 * - Suggestions basées sur les tags existants
 */
export const TagInput: React.FC<TagInputProps> = ({
  selectedTags,
  onChange,
  disabled = false,
}) => {
  const [inputValue, setInputValue] = useState('');
  const [suggestions, setSuggestions] = useState<Tag[]>([]);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [allTags, setAllTags] = useState<Tag[]>([]);

  // Charger tous les tags au montage
  useEffect(() => {
    loadTags();
  }, []);

  const loadTags = async () => {
    try {
      const tags = await tagsService.getMyTags();
      setAllTags(tags);
    } catch (error) {
      console.error('Erreur lors du chargement des tags:', error);
    }
  };

  // Filtrer les suggestions en fonction de la saisie
  useEffect(() => {
    if (inputValue.trim()) {
      const filtered = allTags.filter(
        (tag) =>
          tag.label.toLowerCase().includes(inputValue.toLowerCase()) &&
          !selectedTags.includes(tag.label)
      );
      setSuggestions(filtered);
      setShowSuggestions(filtered.length > 0);
    } else {
      setSuggestions([]);
      setShowSuggestions(false);
    }
  }, [inputValue, allTags, selectedTags]);

  const handleKeyDown = (e: KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter' && inputValue.trim()) {
      e.preventDefault();
      addTag(inputValue.trim());
    } else if (e.key === 'Backspace' && !inputValue && selectedTags.length > 0) {
      // Supprimer le dernier tag si on appuie sur Backspace avec input vide
      removeTag(selectedTags[selectedTags.length - 1]);
    }
  };

  const addTag = (tagLabel: string) => {
    // Normaliser le tag (première lettre en majuscule)
    const normalized = tagLabel.charAt(0).toUpperCase() + tagLabel.slice(1);
    
    if (!selectedTags.includes(normalized)) {
      onChange([...selectedTags, normalized]);
      setInputValue('');
      setShowSuggestions(false);
    }
  };

  const removeTag = (tagLabel: string) => {
    onChange(selectedTags.filter((t) => t !== tagLabel));
  };

  const selectSuggestion = (tag: Tag) => {
    addTag(tag.label);
  };

  return (
    <div className="space-y-2">
      {/* Tags sélectionnés */}
      <div className="flex flex-wrap gap-2 min-h-[40px] p-2 border rounded-md bg-white">
        {selectedTags.map((tag) => (
          <Badge
            key={tag}
            variant="secondary"
            className="flex items-center gap-1 px-2 py-1"
          >
            <TagIcon className="h-3 w-3" />
            <span>{tag}</span>
            {!disabled && (
              <button
                type="button"
                onClick={() => removeTag(tag)}
                className="ml-1 hover:bg-gray-300 rounded-full p-0.5"
              >
                <X className="h-3 w-3" />
              </button>
            )}
          </Badge>
        ))}
        
        {/* Input pour ajouter des tags */}
        <Input
          type="text"
          value={inputValue}
          onChange={(e) => setInputValue(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder={selectedTags.length === 0 ? "Ajouter des tags..." : ""}
          disabled={disabled}
          className="flex-1 min-w-[120px] border-0 focus:ring-0 shadow-none px-0"
        />
      </div>

      {/* Suggestions */}
      {showSuggestions && !disabled && (
        <div className="border rounded-md bg-white shadow-sm max-h-48 overflow-y-auto">
          {suggestions.map((tag) => (
            <button
              key={tag.id}
              type="button"
              onClick={() => selectSuggestion(tag)}
              className="w-full px-3 py-2 text-left hover:bg-gray-100 flex items-center gap-2"
            >
              <TagIcon className="h-4 w-4 text-gray-500" />
              <span>{tag.label}</span>
              <span className="ml-auto text-xs text-gray-500">
                {tag.usageCount} note{tag.usageCount !== 1 ? 's' : ''}
              </span>
            </button>
          ))}
        </div>
      )}

      {/* Aide */}
      <p className="text-sm text-gray-500">
        Appuyez sur <kbd className="px-1 py-0.5 bg-gray-200 rounded text-xs">Entrée</kbd> pour ajouter un tag
      </p>
    </div>
  );
};

export default TagInput;
