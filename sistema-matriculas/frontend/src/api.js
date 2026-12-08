// Cliente HTTP da API. As credenciais (HTTP Basic) ficam apenas na sessão do navegador (sessionStorage).

const BASE = import.meta.env.VITE_API_URL || '/api';
const CHAVE = 'sistema-matriculas-auth';

function cabecalhoBasic(login, senha) {
  const bytes = new TextEncoder().encode(`${login}:${senha}`);
  let binario = '';
  bytes.forEach((b) => {
    binario += String.fromCharCode(b);
  });
  return `Basic ${btoa(binario)}`;
}

export function salvarCredenciais(login, senha) {
  sessionStorage.setItem(CHAVE, cabecalhoBasic(login, senha));
}

export function limparSessao() {
  sessionStorage.removeItem(CHAVE);
}

export function temSessao() {
  return sessionStorage.getItem(CHAVE) !== null;
}

export async function chamar(caminho, { metodo = 'GET', corpo } = {}) {
  const headers = { Accept: 'application/json' };
  const autorizacao = sessionStorage.getItem(CHAVE);
  if (autorizacao) {
    headers.Authorization = autorizacao;
  }
  if (corpo !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  const resposta = await fetch(BASE + caminho, {
    method: metodo,
    headers,
    body: corpo !== undefined ? JSON.stringify(corpo) : undefined,
  });

  if (resposta.status === 204) {
    return null;
  }
  const dados = await resposta.json().catch(() => null);
  if (!resposta.ok) {
    if (resposta.status === 401) {
      throw new Error('Login ou senha inválidos');
    }
    const mensagem = dados?.detail || dados?.title || `Erro ${resposta.status}`;
    throw new Error(mensagem);
  }
  return dados;
}
