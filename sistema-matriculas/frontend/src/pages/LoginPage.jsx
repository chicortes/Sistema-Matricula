import { useState } from 'react';
import { chamar, limparSessao, salvarCredenciais } from '../api.js';

export default function LoginPage({ onEntrar }) {
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);

  async function entrar(evento) {
    evento.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      salvarCredenciais(login, senha);
      const usuario = await chamar('/auth/me');
      onEntrar(usuario);
    } catch (e) {
      limparSessao();
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <section className="cartao login">
      <h1>Entrar</h1>
      <form onSubmit={entrar}>
        <label>
          Usuário
          <input value={login} onChange={(e) => setLogin(e.target.value)} required autoFocus />
        </label>
        <label>
          Senha
          <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
        </label>
        {erro && <p className="erro">{erro}</p>}
        <button type="submit" disabled={enviando}>{enviando ? 'Entrando...' : 'Entrar'}</button>
      </form>
    </section>
  );
}
