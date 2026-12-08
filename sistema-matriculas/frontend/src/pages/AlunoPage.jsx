import { useEffect, useState } from 'react';
import { chamar } from '../api.js';

const SEMESTRE_PADRAO = '2027-1';

export default function AlunoPage() {
  const [semestre, setSemestre] = useState(SEMESTRE_PADRAO);
  const [disciplinas, setDisciplinas] = useState([]);
  const [matriculas, setMatriculas] = useState([]);
  const [tipos, setTipos] = useState({});
  const [aviso, setAviso] = useState('');
  const [erro, setErro] = useState('');

  async function carregar() {
    try {
      const [listaDisciplinas, listaMatriculas] = await Promise.all([
        chamar(`/disciplinas?semestre=${semestre}`),
        chamar(`/matriculas?semestre=${semestre}`),
      ]);
      setDisciplinas(listaDisciplinas);
      setMatriculas(listaMatriculas);
    } catch (e) {
      setErro(e.message);
    }
  }

  useEffect(() => {
    carregar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [semestre]);

  function matriculaAtiva(disciplinaId) {
    return matriculas.find((m) => m.disciplinaId === disciplinaId && m.status === 'ATIVA');
  }

  async function matricular(disciplina) {
    setAviso('');
    setErro('');
    try {
      await chamar('/matriculas', {
        metodo: 'POST',
        corpo: { disciplinaId: disciplina.id, tipo: tipos[disciplina.id] || 'OBRIGATORIA' },
      });
      setAviso(`Matrícula confirmada em ${disciplina.nome}.`);
      carregar();
    } catch (e) {
      setErro(e.message);
    }
  }

  async function cancelar(matricula) {
    setAviso('');
    setErro('');
    try {
      await chamar(`/matriculas/${matricula.id}`, { metodo: 'DELETE' });
      setAviso('Matrícula cancelada.');
      carregar();
    } catch (e) {
      setErro(e.message);
    }
  }

  const nomeDisciplina = (id) => disciplinas.find((d) => d.id === id)?.nome ?? id;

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
        <p className="ajuda">Até 4 disciplinas obrigatórias e 2 optativas por semestre.</p>
      </section>

      {aviso && <p className="aviso">{aviso}</p>}
      {erro && <p className="erro">{erro}</p>}

      <section className="cartao">
        <h2>Disciplinas oferecidas</h2>
        {disciplinas.length === 0 && <p>Nenhuma disciplina neste semestre.</p>}
        <table>
          <thead>
            <tr><th>Código</th><th>Disciplina</th><th>Situação</th><th>Tipo</th><th></th></tr>
          </thead>
          <tbody>
            {disciplinas.map((d) => {
              const ativa = matriculaAtiva(d.id);
              return (
                <tr key={d.id}>
                  <td>{d.codigo}</td>
                  <td>{d.nome}</td>
                  <td>{d.status}</td>
                  <td>
                    <select
                      value={tipos[d.id] || 'OBRIGATORIA'}
                      onChange={(e) => setTipos({ ...tipos, [d.id]: e.target.value })}
                      disabled={!!ativa}
                    >
                      <option value="OBRIGATORIA">Obrigatória</option>
                      <option value="OPTATIVA">Optativa</option>
                    </select>
                  </td>
                  <td>
                    <button onClick={() => matricular(d)} disabled={!!ativa || d.status !== 'PREVISTA'}>
                      {ativa ? 'Matriculado' : 'Matricular'}
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </section>

      <section className="cartao">
        <h2>Minhas matrículas</h2>
        {matriculas.length === 0 && <p>Você não tem matrículas neste semestre.</p>}
        <ul className="lista">
          {matriculas.map((m) => (
            <li key={m.id}>
              {nomeDisciplina(m.disciplinaId)} · {m.tipo} · {m.status}
              {m.status === 'ATIVA' && (
                <button className="secundario" onClick={() => cancelar(m)}>Cancelar</button>
              )}
            </li>
          ))}
        </ul>
      </section>
    </>
  );
}
