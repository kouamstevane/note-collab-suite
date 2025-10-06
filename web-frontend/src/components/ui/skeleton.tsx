import React from 'react';

interface SkeletonProps {
  className?: string;
}

/**
 * Composant Skeleton pour les états de chargement
 * Affiche une animation de pulsation pour simuler le chargement
 */
export const Skeleton: React.FC<SkeletonProps> = ({ className = '' }) => {
  return (
    <div
      className={`animate-pulse bg-gray-200 rounded ${className}`}
      aria-label="Chargement..."
    />
  );
};

/**
 * Skeleton pour une carte de note
 */
export const NoteCardSkeleton: React.FC = () => {
  return (
    <div className="bg-white rounded-lg shadow-md p-6 border border-gray-200">
      {/* Titre */}
      <Skeleton className="h-6 w-3/4 mb-4" />
      
      {/* Contenu */}
      <Skeleton className="h-4 w-full mb-2" />
      <Skeleton className="h-4 w-5/6 mb-2" />
      <Skeleton className="h-4 w-4/6 mb-4" />
      
      {/* Footer avec date et actions */}
      <div className="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
        <Skeleton className="h-4 w-32" />
        <div className="flex space-x-2">
          <Skeleton className="h-8 w-8 rounded" />
          <Skeleton className="h-8 w-8 rounded" />
        </div>
      </div>
    </div>
  );
};

/**
 * Grille de skeleton loaders pour la liste des notes
 */
export const NotesListSkeleton: React.FC<{ count?: number }> = ({ count = 6 }) => {
  return (
    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      {Array.from({ length: count }).map((_, index) => (
        <NoteCardSkeleton key={index} />
      ))}
    </div>
  );
};

export default Skeleton;
