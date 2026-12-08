import { useEffect, useState } from 'react';
import { chamar } from '../api.js';

const SEMESTRE_PADRAO = '2027-1';

/** Formulário simples: guarda os campos, envia por POST e mostra o resultado. */
function Formulario({ titulo, campos, valoresIniciais, onEnviar, textoBotao = 'Salvar' }) {
  const [valores, setValores] = useState(valoresIniciais);
  const [mensagem, setMensagem] = useState('');
  const [erro, setErro] = useState('');

  async function enviar(evento) {
    evento.preventDefault();
    setMensagem('');
    setErro('');
    try {
      await onEnviar(valores);
      setMensagem('Concluído.');
    } catch (e) {
      setErro(e.message);
    }
  }

  return (
    <section className="cartao">
      <h2>{titulo}</h2>
      <form onSubmit={enviar} className="grade">
        {campos.map((campo) => (
          <label key={campo.nome}>
            {campo.rotulo}
            {campo.opcoes ? (
              <select
                value={valores[campo.nome] ?? ''}
                onChange={(e) => setValores({ ...valores, [campo.nome]: e.target.value })}
                required={campo.obrigatorio}
              >
                <option value="">Selecione</option>
                {campo.opcoes.map((o) => (
                  <option key={o.valor} value={o.valor}>{o.rotulo}</option>
                ))}
              </select>
            ) : (
              <input
                type={campo.tipo || 'text'}
                value={valores[campo.nome] ?? ''}
                onChange={(e) => setValores({ ...valores, [campo.nome]: e.target.value })}
                required={campo.obrigatorio}
                pattern={campo.padrao}
                title={campo.dica}
              />
            )}
          </label>
        ))}
        <div className="acoes">
          <button type="submit">{textoBotao}</button>
        </div>
      </form>
      {mensagem && <p className="aviso">{mensagem}</p>}
      {erro && <p className="erro">{erro}</p>}
    </section>
  );
}

export default function SecretariaPage() {
  const [cursos, setCursos] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [recarregar, setRecarregar] = useState(0);

  useEffect(() => {
    chamar('/cursos').then(setCursos).catch(() => {});
    chamar('/secretaria/professores').then(setProfessores).catch(() => {});
  }, [recarregar]);

  const opcoesCursos = cursos.map((c) => ({ valor: c.id, rotulo: c.nome }));
  const opcoesProfessores = professores.map((p) => ({ valor: p.id, rotulo: p.nome }));

  return (
    <>
      <Formulario
        titulo="Novo curso"
        campos={[
          { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
          { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
        ]}
        valoresIniciais={{}}
        onEnviar={async (v) => {
          await chamar('/secretaria/cursos', { metodo: 'POST', corpo: { nome: v.nome, creditos: Number(v.creditos) } });
          setRecarregar((n) => n + 1);
        }}
      />

      <Formulario
        titulo="Nova disciplina"
        campos={[
          { nome: 'codigo', rotulo: 'Código', obrigatorio: true },
          { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
          { nome: 'cursoId', rotulo: 'Curso', obrigatorio: true, opcoes: opcoesCursos },
          { nome: 'professorId', rotulo: 'Professor', obrigatorio: true, opcoes: opcoesProfessores },
          { nome: 'semestre', rotulo: 'Semestre', obrigatorio: true, padrao: '\\d{4}-[12]', dica: 'AAAA-1 ou AAAA-2' },
        ]}
        valoresIniciais={{ semestre: SEMESTRE_PADRAO }}
        onEnviar={(v) => chamar('/secretaria/disciplinas', { metodo: 'POST', corpo: v })}
      />

      <Formulario
        titulo="Novo usuário"
        campos={[
          { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
          { nome: 'login', rotulo: 'Login', obrigatorio: true },
          { nome: 'senha', rotulo: 'Senha (mín. 8, com letras e números)', tipo: 'password', obrigatorio: true },
          {
            nome: 'papel',
            rotulo: 'Papel',
            obrigatorio: true,
            opcoes: [
              { valor: 'ALUNO', rotulo: 'Aluno' },
              { valor: 'PROFESSOR', rotulo: 'Professor' },
              { valor: 'SECRETARIA', rotulo: 'Secretaria' },
            ],
          },
          { nome: 'matricula', rotulo: 'Matrícula (aluno)' },
          { nome: 'cursoId', rotulo: 'Curso (aluno)', opcoes: opcoesCursos },
          { nome: 'departamento', rotulo: 'Departamento (professor)' },
        ]}
        valoresIniciais={{}}
        onEnviar={async (v) => {
          await chamar('/secretaria/usuarios', { metodo: 'POST', corpo: v });
          setRecarregar((n) => n + 1);
        }}
      />

      <Formulario
        titulo="Gerar currículo do semestre"
        campos={[{ nome: 'semestre', rotulo: 'Semestre', obrigatorio: true, padrao: '\\d{4}-[12]' }]}
        valoresIniciais={{ semestre: SEMESTRE_PADRAO }}
        textoBotao="Gerar"
        onEnviar={(v) => chamar(`/secretaria/curriculos/${v.semestre}`, { metodo: 'POST' })}
      />

      <Formulario
        titulo="Abrir período de matrícula"
        campos={[
          { nome: 'semestre', rotulo: 'Semestre', obrigatorio: true, padrao: '\\d{4}-[12]' },
          { nome: 'inicio', rotulo: 'Início', tipo: 'date', obrigatorio: true },
          { nome: 'fim', rotulo: 'Fim', tipo: 'date', obrigatorio: true },
        ]}
        valoresIniciais={{ semestre: SEMESTRE_PADRAO }}
        textoBotao="Abrir período"
        onEnviar={(v) => chamar('/secretaria/periodos', { metodo: 'POST', corpo: v })}
      />

      <Formulario
        titulo="Encerrar período de matrícula"
        campos={[{ nome: 'semestre', rotulo: 'Semestre', obrigatorio: true, padrao: '\\d{4}-[12]' }]}
        valoresIniciais={{ semestre: SEMESTRE_PADRAO }}
        textoBotao="Encerrar e verificar turmas"
        onEnviar={(v) => chamar(`/secretaria/periodos/${v.semestre}/encerramento`, { metodo: 'POST' })}
      />
    </>
  );
}
