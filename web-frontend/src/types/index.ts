// Types pour l'utilisateur
export interface User {
  id: number;
  username: string;
  email: string;
  createdAt?: string;
}

// Types pour l'authentification
export interface AuthResponse {
  token: string;
  user: User;
}

export interface LoginCredentials {
  email: string;
  password: string;
}

export interface RegisterData {
  email: string;
  password: string;
}

// Types pour les tags
export interface Tag {
  id: number;
  label: string;
  usageCount?: number;
}

// Types pour les notes
export interface Note {
  id: number;
  title: string;
  contentMd: string;
  ownerEmail: string;
  visibility: 'PRIVATE' | 'SHARED' | 'PUBLIC';
  createdAt: string;
  updatedAt: string;
  tags: Tag[];
  // Deprecated - utiliser visibility à la place
  shared?: boolean;
}

export interface CreateNoteDto {
  title: string;
  contentMd: string;
  tagLabels?: string[];
}

export interface UpdateNoteDto {
  title?: string;
  contentMd?: string;
  tagLabels?: string[];
}

// Types pour les collaborations
export interface Collaboration {
  id: number;
  noteId: number;
  userId: number;
  permission: 'READ' | 'WRITE';
  sharedAt: string;
}

// Type pour les erreurs API
export interface ApiError {
  message: string;
  statusCode: number;
  timestamp?: string;
}
