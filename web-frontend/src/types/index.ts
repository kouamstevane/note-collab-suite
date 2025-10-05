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
  username: string;
  email: string;
  password: string;
}

// Types pour les notes
export interface Note {
  id: number;
  title: string;
  content: string;
  userId: number;
  createdAt: string;
  updatedAt: string;
  shared?: boolean;
}

export interface CreateNoteDto {
  title: string;
  content: string;
}

export interface UpdateNoteDto {
  title?: string;
  content?: string;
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
