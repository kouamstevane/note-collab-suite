import { useParams } from 'react-router-dom';

const PublicNoteViewPage = () => {
  const { url_token } = useParams<{ url_token: string }>();

  return (
    <div style={{ padding: '2rem', maxWidth: '800px', margin: '0 auto' }}>
      <h1>🌐 Note Publique</h1>
      <p>Token d'URL : <code>{url_token}</code></p>
      <p>Cette page affichera une note partagée publiquement (lecture seule).</p>
    </div>
  );
};

export default PublicNoteViewPage;
