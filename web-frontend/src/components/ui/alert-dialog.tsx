import React from 'react';
import { Button } from './button';

interface AlertDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  children: React.ReactNode;
}

interface AlertDialogContentProps {
  className?: string;
  children: React.ReactNode;
}

interface AlertDialogHeaderProps {
  children: React.ReactNode;
}

interface AlertDialogTitleProps {
  children: React.ReactNode;
}

interface AlertDialogDescriptionProps {
  children: React.ReactNode;
}

interface AlertDialogFooterProps {
  className?: string;
  children: React.ReactNode;
}

interface AlertDialogCancelProps {
  children: React.ReactNode;
  onClick?: () => void;
}

interface AlertDialogActionProps {
  children: React.ReactNode;
  onClick?: () => void;
  className?: string;
}

const AlertDialog: React.FC<AlertDialogProps> = ({ open, onOpenChange: _onOpenChange, children }) => {
  if (!open) return null;

  return (
    <div className="fixed inset-0 z-50 bg-black/80 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-lg max-w-lg w-full max-h-[85vh] overflow-y-auto">
        {children}
      </div>
    </div>
  );
};

const AlertDialogContent: React.FC<AlertDialogContentProps> = ({ className = '', children }) => (
  <div className={`p-6 ${className}`}>
    {children}
  </div>
);

const AlertDialogHeader: React.FC<AlertDialogHeaderProps> = ({ children }) => (
  <div className="mb-4">
    {children}
  </div>
);

const AlertDialogTitle: React.FC<AlertDialogTitleProps> = ({ children }) => (
  <h2 className="text-lg font-semibold text-gray-900">
    {children}
  </h2>
);

const AlertDialogDescription: React.FC<AlertDialogDescriptionProps> = ({ children }) => (
  <p className="text-sm text-gray-600 mt-2">
    {children}
  </p>
);

const AlertDialogFooter: React.FC<AlertDialogFooterProps> = ({ className = '', children }) => (
  <div className={`flex justify-end space-x-3 pt-4 ${className}`}>
    {children}
  </div>
);

const AlertDialogCancel: React.FC<AlertDialogCancelProps> = ({ children, onClick }) => (
  <Button variant="outline" onClick={onClick}>
    {children}
  </Button>
);

const AlertDialogAction: React.FC<AlertDialogActionProps> = ({
  children,
  onClick,
  className = ''
}) => (
  <Button onClick={onClick} className={className}>
    {children}
  </Button>
);

export {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
};
