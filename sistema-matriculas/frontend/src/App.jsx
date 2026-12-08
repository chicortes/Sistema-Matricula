import { useEffect, useState } from 'react';
import { chamar, limparSessao, temSessao } from './api.js';
import LoginPage from './pages/LoginPage.jsx';
import AlunoPage from './pages/AlunoPage.jsx';
import ProfessorPage from './pages/ProfessorPage.jsx';
import SecretariaPage from './pages/SecretariaPage.jsx';

const NOMES_PAPEIS = {
  ALUNO: 'Aluno',
  PROFESSOR: 'Professor',
  SECRETARIA: 'Secretaria',
};

export default function App() {
  const [usuario, setUsuario] = useState(null);
  const [carregando, setCarregando] = useState(temSessao());

  useEffect(() => {
    if (!temSessao()) {
      return;
    }
    chamar('/auth/me')
      .then(setUsuario)
      .catch(() => limparSessao())
      .finally(() => setCarregando(false));
  }, []);

  function sair() {
    limparSessao();
    setUsuario(null);
  }

  if (carregando) {
    return <p className="centro">Carregando...</p>;
  }

  if (!usuario) {
    return <LoginPage onEntrar={setUsuario} />;
  }

  return (
    <>
      <header className="topo">
        <strong>Sistema de Matrículas</strong>
        <span>
          {usuario.nome} ({NOMES_PAPEIS[usuario.papel]})
          <button className="secundario" onClick={sair}>Sair</button>
        </span>
      </header>
      <main>
        {usuario.papel === 'ALUNO' && <AlunoPage />}
        {usuario.papel === 'PROFESSOR' && <ProfessorPage usuario={usuario} />}
        {usuario.papel === 'SECRETARIA' && <SecretariaPage />}
      </main>
    </>
  );
}
