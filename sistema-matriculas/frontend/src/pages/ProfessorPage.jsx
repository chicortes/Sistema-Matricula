import { useEffect, useState } from 'react';
import { chamar } from '../api.js';

const SEMESTRE_PADRAO = '2027-1';

export default function ProfessorPage({ usuario }) {
  const [semestre, setSemestre] = useState(SEMESTRE_PADRAO);
  const [disciplinas, setDisciplinas] = useState([]);
  const [alunos, setAlunos] = useState(null);
  const [disciplinaSelecionada, setDisciplinaSelecionada] = useState(null);
  const [erro, setErro] = useState('');

  useEffect(() => {
    chamar(`/disciplinas?semestre=${semestre}`)
      .then((lista) => setDisciplinas(lista.filter((d) => d.professorId === usuario.id)))
      .catch((e) => setErro(e.message));
  }, [semestre, usuario.id]);

  async function verAlunos(disciplina) {
    setErro('');
    setDisciplinaSelecionada(disciplina);
    try {
      setAlunos(await chamar(`/disciplinas/${disciplina.id}/alunos`));
    } catch (e) {
      setAlunos(null);
      setErro(e.message);
    }
  }

  return (
    <>
      <section className="cartao">
        <h2>Semestre</h2>
        <input
          value={semestre}
          onChange={(e) => setSemestre(e.target.value)}
          pattern="\d{4}-[12]"
          title="Use o formato AAAA-1 ou AAAA-2"
        />
      </section>

      {erro && <p className="erro">{erro}</p>}

      <section className="cartao">
        <h2>Minhas disciplinas</h2>
        {disciplinas.length === 0 && <p>Nenhuma disciplina sua neste semestre.</p>}
        <ul className="lista">
          {disciplinas.map((d) => (
            <li key={d.id}>
              {d.codigo} · {d.nome} · {d.status}
              <button className="secundario" onClick={() => verAlunos(d)}>Ver alunos</button>
            </li>
          ))}
        </ul>
      </section>

      {disciplinaSelecionada && alunos && (
        <section className="cartao">
          <h2>Alunos matriculados em {disciplinaSelecionada.nome}</h2>
          {alunos.length === 0 && <p>Nenhum aluno matriculado.</p>}
          <ul className="lista">
            {alunos.map((a) => (
              <li key={a.id}>{a.nome} ({a.login})</li>
            ))}
          </ul>
        </section>
      )}
    </>
  );
}
