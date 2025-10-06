import React from 'react';
import { FileText, Search, Filter } from 'lucide-react';

interface EmptyStateProps {
  type?: 'no-notes' | 'no-results' | 'no-filter-results';
  title?: string;
  description?: string;
  action?: React.ReactNode;
}

/**
 * Composant EmptyState pour afficher un message quand il n'y a pas de données
 */
export const EmptyState: React.FC<EmptyStateProps> = ({
  type = 'no-notes',
  title,
  description,
  action,
}) => {
  // Configuration par défaut selon le type
  const configs = {
    'no-notes': {
      icon: FileText,
      title: 'Aucune note pour le moment',
      description: 'Commencez par créer votre première note pour organiser vos idées.',
    },
    'no-results': {
      icon: Search,
      title: 'Aucun résultat trouvé',
      description: 'Essayez de modifier votre recherche ou vos filtres.',
    },
    'no-filter-results': {
      icon: Filter,
      title: 'Aucune note ne correspond aux filtres',
      description: 'Essayez de supprimer certains filtres pour voir plus de résultats.',
    },
  };

  const config = configs[type];
  const Icon = config.icon;

  return (
    <div className="flex flex-col items-center justify-center py-16 px-4">
      <div className="bg-gray-100 rounded-full p-6 mb-6">
        <Icon className="h-16 w-16 text-gray-400" />
      </div>
      
      <h3 className="text-xl font-semibold text-gray-900 mb-2">
        {title || config.title}
      </h3>
      
      <p className="text-gray-600 text-center max-w-md mb-6">
        {description || config.description}
      </p>
      
      {action && (
        <div className="mt-4">
          {action}
        </div>
      )}
    </div>
  );
};

export default EmptyState;
