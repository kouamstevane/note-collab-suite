import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { useStore } from '../context/useStore';
import api from '../services/api';
import type { Note } from '../types';

const NotesPage = () => {
  const navigate = useNavigate();
  const { user, notes, setNotes, logout } = useStore();

  useEffect(() => {
    fetchNotes();
  }, []);

  const fetchNotes = async () => {
    try {
      const response = await api.get<Note[]>('/notes');
      setNotes(response.data);
    } catch (error: any) {
      toast.error('Erreur lors du chargement des notes');
    }
  };

  const handleLogout = () => {
    logout();
    toast.info('Déconnexion réussie');
    navigate('/');
  };

  return (
    <div style={{ padding: '2rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
        <div>
          <h1>Mes Notes</h1>
          <p>Bienvenue, {user?.username} !</p>
        </div>
        <button 
          onClick={handleLogout}
          style={{ padding: '0.5rem 1rem', cursor: 'pointer' }}
        >
          Déconnexion
        </button>
      </div>

      {notes.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '3rem' }}>
          <p>Aucune note pour le moment.</p>
          <button 
            style={{ marginTop: '1rem', padding: '0.75rem 1.5rem', fontSize: '1rem', cursor: 'pointer' }}
          >
            Créer une note
          </button>
        </div>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(250px, 1fr))', gap: '1rem' }}>
          {notes.map((note) => (
            <div 
              key={note.id}
              style={{ 
                border: '1px solid #ddd', 
                borderRadius: '8px', 
                padding: '1rem',
                cursor: 'pointer',
                transition: 'box-shadow 0.2s'
              }}
            >
              <h3>{note.title}</h3>
              <p style={{ color: '#666', fontSize: '0.9rem' }}>
                {note.contentMd.substring(0, 100)}...
              </p>
              <small style={{ color: '#999' }}>
                {new Date(note.updatedAt).toLocaleDateString()}
              </small>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default NotesPage;
