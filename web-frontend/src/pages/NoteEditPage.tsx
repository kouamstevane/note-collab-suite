import { useParams } from 'react-router-dom';

const NoteEditPage = () => {
  const { id } = useParams<{ id: string }>();

  return (
    <div>
      <h1>✏️ Édition de la Note #{id}</h1>
      <p>Cette page permettra d'éditer ou créer une note.</p>
    </div>
  );
};

export default NoteEditPage;
