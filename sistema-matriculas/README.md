# 🏷️ Sistema de Matrículas 🎓

> [!NOTE]
> Sistema web para matrícula de alunos em disciplinas de uma universidade. Alunos se matriculam e cancelam durante o período de matrícula, professores consultam suas turmas e a secretaria controla cursos, disciplinas, currículo e períodos. Projeto do Laboratório 03 da disciplina DIAW (Engenharia de Software, PUC Minas).

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O sistema aplica as regras de negócio da matrícula universitária: limite de 4 disciplinas obrigatórias e 2 optativas por semestre, período de matrícula com datas definidas, disciplina ativa apenas com pelo menos 3 alunos e lotação máxima de 60 alunos. Cada matrícula confirmada notifica o Sistema de Cobranças. Todos os perfis fazem login com usuário e senha.
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.0-007ec6?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-7-007ec6?style=for-the-badge&logo=vite&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB_Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white)
![Licença](https://img.shields.io/badge/Licença-MIT-007ec6?style=for-the-badge)

---

## 📚 Índice

- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Modelo de Análise](#-modelo-de-análise)
  - [Atores e casos de uso](#atores-e-casos-de-uso)
  - [Histórias de usuário](#histórias-de-usuário)
  - [Regras de negócio](#regras-de-negócio)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Exemplos de diagramas](#exemplos-de-diagramas)
  - [Autenticação e autorização](#autenticação-e-autorização)
  - [API REST](#api-rest)
  - [Decisões e limitações](#decisões-e-limitações)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Banco de Dados (MongoDB Atlas)](#-banco-de-dados-mongodb-atlas)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
  - [Primeiro acesso](#primeiro-acesso)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis

* 🌐 **Demo Online:** ...
  > 💻 **Descrição:** aplicação publicada (front-end estático e API Spring Boot).
* 📖 **Documentação da API:** endpoints descritos na seção [API REST](#api-rest).
  > 📚 **Descrição:** lista de rotas, papéis e códigos de resposta.

---

## 📝 Sobre o Projeto

Uma universidade quer informatizar o processo de matrícula. A secretaria gera o currículo de cada semestre e mantém cursos, disciplinas, professores e alunos. Os alunos escolhem disciplinas dentro de um período de matrícula. Uma disciplina só acontece se atingir o número mínimo de alunos, e as inscrições se encerram quando a turma lota.

**Por que ele existe:** é o projeto prático do Laboratório 03, em que os alunos modelam e implementam um sistema real a partir da descrição de um Product Owner.

**Qual problema ele resolve:** centraliza a matrícula, aplica as regras automaticamente e evita turmas inviáveis ou acima da capacidade.

**Contexto:** acadêmico (disciplina DIAW, 2º período de Engenharia de Software).

> [!NOTE]
> Os valores de semestre usados nos exemplos (`2027-1`) são apenas ilustrativos.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação:** login com usuário e senha para alunos, professores e secretaria, com senha validada no cadastro (mínimo de 8 caracteres, com letras e números).
- 🎓 **Matrícula do aluno:** escolha de até 4 disciplinas obrigatórias e 2 optativas por semestre.
- ❌ **Cancelamento:** o aluno pode cancelar matrículas enquanto o período estiver aberto.
- 👩‍🏫 **Consulta do professor:** lista os alunos matriculados nas disciplinas que leciona.
- 🗂️ **Gestão pela secretaria:** cadastro de cursos, disciplinas, professores, alunos e secretarias, geração do currículo e abertura do período de matrícula.
- ⚙️ **Encerramento de período:** cancela disciplinas com menos de 3 alunos e ativa as demais.
- 💳 **Integração com cobrança:** cada matrícula confirmada notifica o Sistema de Cobranças (nesta versão, a notificação é registrada em log).

---

## 📋 Modelo de Análise

### Atores e casos de uso

- **Aluno:** faz login, consulta disciplinas, se matricula, cancela matrículas e consulta as próprias matrículas.
- **Professor:** faz login e consulta os alunos matriculados nas próprias disciplinas.
- **Secretaria:** faz login, gerencia cursos, disciplinas, professores, alunos e secretarias, gera o currículo, abre e encerra o período de matrícula.
- **Sistema de Cobranças (externo):** recebe a notificação de cada matrícula confirmada.

```mermaid
flowchart LR
    Aluno([Aluno])
    Professor([Professor])
    Secretaria([Secretaria])
    Cobranca([Sistema de Cobranças])

    subgraph Sistema de Matrículas
        UC1((Autenticar))
        UC2((Consultar disciplinas))
        UC3((Matricular-se em disciplina))
        UC4((Cancelar matrícula))
        UC5((Consultar minhas matrículas))
        UC6((Consultar alunos da disciplina))
        UC7((Gerar currículo))
        UC8((Gerir cursos e disciplinas))
        UC9((Gerir usuários))
        UC10((Abrir período de matrícula))
        UC11((Encerrar período de matrícula))
        UC12((Notificar cobrança))
    end

    Aluno --- UC1
    Aluno --- UC2
    Aluno --- UC3
    Aluno --- UC4
    Aluno --- UC5
    Professor --- UC1
    Professor --- UC6
    Secretaria --- UC1
    Secretaria --- UC7
    Secretaria --- UC8
    Secretaria --- UC9
    Secretaria --- UC10
    Secretaria --- UC11
    Cobranca --- UC12
    UC3 -. inclui .-> UC12
```

### Histórias de usuário

**Aluno**

- **HU01.** Como aluno, quero fazer login com usuário e senha, para acessar o sistema com segurança.
  - *Critério:* credenciais inválidas são recusadas com mensagem genérica.
- **HU02.** Como aluno, quero ver as disciplinas do semestre, para escolher as que vou cursar.
  - *Critério:* a lista mostra código, nome, situação e tipo de matrícula.
- **HU03.** Como aluno, quero me matricular em até 4 disciplinas obrigatórias, para cumprir minha grade.
  - *Critério:* a 5ª matrícula obrigatória no semestre é recusada.
- **HU04.** Como aluno, quero me matricular em até 2 disciplinas optativas, para complementar minha carga.
  - *Critério:* a 3ª matrícula optativa no semestre é recusada.
- **HU05.** Como aluno, quero cancelar uma matrícula, para desistir de uma disciplina.
  - *Critério:* o cancelamento só é aceito com o período de matrícula aberto.
- **HU06.** Como aluno, quero ver minhas matrículas do semestre, para conferir minha situação.
- **HU07.** Como aluno, quero ser avisado de que a turma está lotada, para não tentar uma matrícula inútil.
  - *Critério:* ao atingir 60 alunos matriculados, a disciplina não aceita novas matrículas.
- **HU08.** Como aluno, quero que cada matrícula gere a cobrança correspondente, para pagar as disciplinas do semestre.
  - *Critério:* o Sistema de Cobranças é notificado a cada matrícula confirmada.

**Professor**

- **HU09.** Como professor, quero fazer login, para acessar o sistema.
- **HU10.** Como professor, quero ver os alunos matriculados em cada disciplina que leciono, para saber quem frequenta a turma.
  - *Critério:* o professor não consulta disciplinas de outros professores.

**Secretaria**

- **HU11.** Como secretaria, quero cadastrar e manter cursos com nome e número de créditos, para organizar a oferta.
- **HU12.** Como secretaria, quero cadastrar disciplinas vinculadas a um curso e a um professor, para montar o currículo.
- **HU13.** Como secretaria, quero gerar o currículo de cada semestre, para publicar as disciplinas oferecidas.
- **HU14.** Como secretaria, quero abrir o período de matrícula com datas de início e fim, para controlar quando alunos podem se matricular.
- **HU15.** Como secretaria, quero encerrar o período e cancelar disciplinas com menos de 3 alunos, para não manter turmas inviáveis.
  - *Critério:* o encerramento só é aceito depois da data final do período.
- **HU16.** Como secretaria, quero cadastrar professores, alunos e outras secretarias, para que possam acessar o sistema.

### Regras de negócio

| Código | Regra |
|---|---|
| RN01 | Um aluno pode ter no máximo 4 matrículas obrigatórias e 2 optativas por semestre. |
| RN02 | Matrículas e cancelamentos só são aceitos com o período de matrícula do semestre aberto. |
| RN03 | Ao encerrar o período, uma disciplina só fica ativa com pelo menos 3 alunos matriculados; caso contrário é cancelada. |
| RN04 | Uma disciplina aceita no máximo 60 alunos matriculados. |
| RN05 | Cada matrícula confirmada notifica o Sistema de Cobranças. |
| RN06 | Todos os usuários (alunos, professores e secretaria) autenticam com usuário e senha. |

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Framework/Biblioteca:** React 19
* **Linguagem:** JavaScript (ES2020+) com JSX
* **Estilização:** CSS puro (`styles.css`)
* **Gerenciamento de Estado:** `useState` e `useEffect` (estado local por página)
* **Build Tool:** Vite 7

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.0 (Spring Web MVC, Spring Data MongoDB, Spring Security, Bean Validation)
* **Build e dependências:** Apache Maven
* **Banco de Dados:** MongoDB Atlas (Spring Data MongoDB)
* **Autenticação:** HTTP Basic com senhas em BCrypt e autorização por papel (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_SECRETARIA`)

### ⚙️ Infraestrutura & DevOps

* **Containerização:** não incluída nesta versão
* **Cloud:** MongoDB Atlas para o banco; back-end e front-end podem ser publicados em qualquer provedor
* **CI/CD:** não configurado

---

## 🏗 Arquitetura

O back-end segue o padrão em camadas: **controller** (rotas REST), **service** (regras de negócio), **repository** (acesso ao MongoDB) e **model** (documentos). A comunicação com o Sistema de Cobranças fica isolada no pacote **integracao**, atrás da interface `CobrancaGateway`, para que o sistema externo possa ser trocado sem alterar as regras. O front-end é uma aplicação React de página única que conversa com a API em `/api`.

### Exemplos de diagramas

**Visão geral (componentes)**

```mermaid
flowchart LR
    Navegador["Navegador<br/>React + Vite"] -- "HTTP /api (Basic Auth)" --> API
    subgraph API["Back-end Spring Boot"]
        C["controller"] --> S["service<br/>regras RN01 a RN04"]
        S --> R["repository"]
        S --> G["integracao<br/>CobrancaGateway"]
    end
    R --> DB[(MongoDB Atlas)]
    G --> Cobranca["Sistema de Cobranças<br/>(externo)"]
```

**Modelo de classes**

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senhaHash
        +papel() Papel
    }
    class Aluno {
        -String matricula
        -String cursoId
    }
    class Professor {
        -String departamento
    }
    class Secretaria
    class Papel {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }
    class Curso {
        -String id
        -String nome
        -int creditos
    }
    class Disciplina {
        -String id
        -String codigo
        -String nome
        -String cursoId
        -String professorId
        -String semestre
        -StatusDisciplina status
    }
    class StatusDisciplina {
        <<enumeration>>
        PREVISTA
        ATIVA
        CANCELADA
    }
    class Curriculo {
        -String id
        -String semestre
        -List~String~ disciplinaIds
    }
    class Matricula {
        -String id
        -String alunoId
        -String disciplinaId
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -Instant dataHora
    }
    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }
    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
    }
    class PeriodoMatricula {
        -String id
        -String semestre
        -LocalDate inicio
        -LocalDate fim
        +estaAberto(data) boolean
        +jaEncerrado(data) boolean
    }
    class MatriculaService {
        +realizarMatricula(login, disciplinaId, tipo) Matricula
        +cancelarMatricula(login, matriculaId)
        +listarMinhasMatriculas(login, semestre) List
        +alunosMatriculados(login, disciplinaId) List
        +encerrarPeriodo(semestre)
    }
    class SecretariaService {
        +cadastrarCurso(request) Curso
        +cadastrarDisciplina(request) Disciplina
        +cadastrarUsuario(request) Usuario
        +listarProfessores() List
        +gerarCurriculo(semestre) Curriculo
        +abrirPeriodo(semestre, inicio, fim) PeriodoMatricula
    }
    class CobrancaGateway {
        <<interface>>
        +notificarMatricula(matricula)
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario ..> Papel
    Curso "1" --> "*" Disciplina : contém
    Professor "1" --> "*" Disciplina : leciona
    Curriculo ..> Disciplina : referencia
    Aluno "1" --> "*" Matricula : realiza
    Matricula "*" --> "1" Disciplina : refere-se a
    Disciplina --> StatusDisciplina
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
    MatriculaService ..> Matricula
    MatriculaService ..> PeriodoMatricula
    MatriculaService ..> CobrancaGateway
    SecretariaService ..> Curriculo
    SecretariaService ..> PeriodoMatricula
```

**Sequência de matrícula**

```mermaid
sequenceDiagram
    actor Aluno
    participant API as MatriculaController
    participant S as MatriculaService
    participant DB as MongoDB
    participant C as CobrancaGateway

    Aluno->>API: POST /api/matriculas {disciplinaId, tipo}
    API->>S: realizarMatricula(login, disciplinaId, tipo)
    S->>DB: busca disciplina (deve estar PREVISTA)
    S->>DB: busca período do semestre (deve estar aberto)
    S->>DB: conta matrículas do tipo no semestre (RN01)
    S->>DB: conta alunos ativos na disciplina (RN04)
    S->>DB: salva matrícula ATIVA
    S->>C: notificarMatricula(matrícula) (RN05)
    S-->>API: matrícula criada
    API-->>Aluno: 201 Created
```

### Autenticação e autorização

- Cada requisição à API envia o cabeçalho `Authorization: Basic ...` com usuário e senha. Não há sessão no servidor (`STATELESS`).
- A senha é guardada como hash BCrypt. A validação no cadastro exige 8 caracteres, com letras e números.
- O papel do usuário vira autoridade (`ROLE_ALUNO`, `ROLE_PROFESSOR` ou `ROLE_SECRETARIA`) e controla as rotas:
  - `/api/matriculas/**` exige `ROLE_ALUNO`.
  - `/api/secretaria/**` exige `ROLE_SECRETARIA`.
  - `GET /api/disciplinas/{id}/alunos` exige `ROLE_PROFESSOR` ou `ROLE_SECRETARIA`. O professor só vê as próprias disciplinas.
- Sem credenciais válidas a API responde `401` sem o cabeçalho `WWW-Authenticate`, o que evita o popup do navegador.
- O front-end guarda as credenciais apenas na `sessionStorage` da aba. Use HTTPS em produção.

### API REST

| Método | Rota | Papel | Descrição |
|---|---|---|---|
| GET | `/api/auth/me` | qualquer autenticado | Valida as credenciais e devolve o usuário logado |
| GET | `/api/cursos` | qualquer autenticado | Lista os cursos |
| GET | `/api/disciplinas?semestre=2027-1` | qualquer autenticado | Lista as disciplinas do semestre |
| GET | `/api/disciplinas/{id}/alunos` | PROFESSOR (próprias), SECRETARIA | Alunos matriculados (status ATIVA) |
| GET | `/api/matriculas?semestre=2027-1` | ALUNO | Matrículas do aluno no semestre |
| POST | `/api/matriculas` | ALUNO | Cria matrícula `{ "disciplinaId": "...", "tipo": "OBRIGATORIA" }` |
| DELETE | `/api/matriculas/{id}` | ALUNO (própria) | Cancela a matrícula com o período aberto |
| POST | `/api/secretaria/cursos` | SECRETARIA | Cadastra curso `{ "nome", "creditos" }` |
| POST | `/api/secretaria/disciplinas` | SECRETARIA | Cadastra disciplina `{ "codigo", "nome", "cursoId", "professorId", "semestre" }` |
| GET | `/api/secretaria/professores` | SECRETARIA | Lista os professores |
| POST | `/api/secretaria/usuarios` | SECRETARIA | Cadastra aluno, professor ou secretaria |
| POST | `/api/secretaria/curriculos/{semestre}` | SECRETARIA | Gera ou atualiza o currículo do semestre |
| POST | `/api/secretaria/periodos` | SECRETARIA | Abre o período `{ "semestre", "inicio", "fim" }` |
| POST | `/api/secretaria/periodos/{semestre}/encerramento` | SECRETARIA | Encerra o período e ativa ou cancela as disciplinas (RN03) |

Erros de regra de negócio voltam com `422` e um corpo `ProblemDetail` com o campo `detail`. Recurso inexistente retorna `404`, e acesso de outro usuário retorna `403`.

Exemplo:

```bash
curl -u ana:senha1234 -H 'Content-Type: application/json' \
     -d '{"disciplinaId":"<id>","tipo":"OBRIGATORIA"}' \
     http://localhost:8080/api/matriculas
```

### Decisões e limitações

- **Lotação sem trava:** a contagem de 60 alunos é feita antes de salvar. Dois alunos que se matriculam ao mesmo tempo na última vaga podem ultrapassar o limite. Uma versão de produção deveria usar transação ou atualização atômica.
- **Cobrança:** `LogCobrancaGateway` só registra a notificação. Quando uma disciplina é cancelada, suas matrículas são marcadas como canceladas, mas a cobrança já notificada não é estornada, porque o contrato com o sistema de cobranças não foi definido.
- **Senha:** não há recuperação de senha nem troca obrigatória no primeiro acesso.
- **Semestre atual no front-end:** a tela começa em `2027-1` e o usuário pode trocar o semestre manualmente.

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK:** versão **25** (back-end)
* **Apache Maven:** versão **3.9** ou superior
* **Node.js:** versão **22.12+** ou **20.19+** (front-end, com Vite 7)
* **Conta no MongoDB Atlas** (ou um MongoDB local para testes)

---

### 🔑 Variáveis de Ambiente

Configure as variáveis no sistema ou no provedor de deploy. Não versione credenciais.

#### 1 Back-end (Spring Boot)

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | Connection string do MongoDB Atlas (ou local). | `mongodb+srv://usuario:senha@cluster.xxxxx.mongodb.net/?retryWrites=true&w=majority` |
| `MONGODB_DATABASE` | Nome do banco (padrão `matriculas`). | `matriculas` |
| `ADMIN_LOGIN` | Login da primeira secretaria (padrão `secretaria`). | `secretaria` |
| `ADMIN_SENHA` | Senha da primeira secretaria. Sem ela, nenhuma secretaria é criada. | `senha1234` |
| `SERVER_PORT` | Porta da API (padrão `8080`). | `8080` |

> [!NOTE]
> Se a senha do Atlas tiver caracteres especiais (`@ : / ? # %`), codifique-os na URI (por exemplo, `@` vira `%40`).

#### 2 Front-end (React, Vite)

Crie `frontend/.env.local` apenas se precisar mudar a URL da API. Veja `frontend/.env.example`.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | Base da API. Padrão `/api`, encaminhado pelo Vite para `localhost:8080`. | `https://sua-api.exemplo.com/api` |

---

### 💾 Banco de Dados (MongoDB Atlas)

1. Crie um cluster gratuito no MongoDB Atlas.
2. Em **Database Access**, crie um usuário com senha.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` apenas para testes).
4. Em **Database > Connect > Drivers**, copie a connection string e defina `MONGODB_URI`.

Não é preciso criar coleções. O Spring Data cria as coleções `usuarios`, `cursos`, `disciplinas`, `curriculos`, `matriculas` e `periodos_matricula` automaticamente.

---

### 📦 Instalação de Dependências

```bash
# Back-end: baixa as dependências e compila
cd backend
mvn clean install

# Front-end
cd ../frontend
npm install
```

---

### ⚡ Como Executar a Aplicação

Execute em **dois terminais**.

#### Terminal 1: Back-end (Spring Boot)

```bash
cd backend
export MONGODB_URI="mongodb+srv://..."
export ADMIN_SENHA="senha1234"
mvn spring-boot:run
```

🚀 *A API ficará disponível em **http://localhost:8080**.*

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm run dev
```

🎨 *O front-end ficará disponível em **http://localhost:5173**.*

---

### Primeiro acesso

1. Entre com `ADMIN_LOGIN` (padrão `secretaria`) e `ADMIN_SENHA`.
2. Em **Novo curso**, cadastre um curso.
3. Em **Novo usuário**, cadastre um professor (papel `PROFESSOR`) e alguns alunos (papel `ALUNO`, com matrícula e curso).
4. Em **Nova disciplina**, cadastre disciplinas do semestre com o professor responsável.
5. Em **Gerar currículo**, publique o currículo do semestre.
6. Em **Abrir período de matrícula**, defina as datas de início e fim.
7. Os alunos se matriculam pela tela de aluno. Depois de terminado o período, use **Encerrar período de matrícula**.

---

## 🚀 Deploy

1. **Build do front-end:**

```bash
cd frontend
npm run build      # gera frontend/dist
```

2. **Build do back-end:**

```bash
cd backend
mvn clean package  # gera backend/target/sistema-matriculas-0.1.0.jar
```

3. **Configuração de produção:** defina `MONGODB_URI`, `ADMIN_SENHA` e, se necessário, `SERVER_PORT` no provedor. No front-end, defina `VITE_API_URL` com a URL pública da API antes do build. Use HTTPS, porque a autenticação HTTP Basic envia as credenciais em cada requisição.

4. **Execução:**

```bash
java -jar backend/target/sistema-matriculas-0.1.0.jar
```

Sirva a pasta `frontend/dist` com qualquer servidor de arquivos estáticos (Nginx, Vercel, Netlify, GitHub Pages).

---

## 📂 Estrutura de Pastas

```
.
├── README.md                          # 📘 Documentação principal (este arquivo)
├── LICENSE                            # ⚖️ Licença MIT
├── backend/                           # 📁 API Spring Boot
│   ├── pom.xml                        # 🛠️ Build e dependências (Maven)
│   ├── src/main/resources/
│   │   └── application.properties     # ⚙️ Configuração (MongoDB, seed da secretaria)
│   ├── src/main/java/br/edu/pucminas/matriculas/
│   │   ├── MatriculasApplication.java # 🚀 Ponto de entrada
│   │   ├── config/                    # 🔧 Segurança, relógio e seed da secretaria
│   │   ├── controller/                # 🎮 Endpoints REST
│   │   ├── dto/                       # ✉️ Objetos de entrada e saída (sem senha)
│   │   ├── exception/                 # 💥 Exceções de negócio e handler ProblemDetail
│   │   ├── integracao/                # 🔌 CobrancaGateway (sistema de cobranças)
│   │   ├── model/                     # 🧬 Documentos e enums do domínio
│   │   ├── repository/                # 🗄️ Repositórios Spring Data MongoDB
│   │   ├── security/                  # 🛡️ UserDetailsService (login)
│   │   └── service/                   # ⚙️ Regras de matrícula e cadastros
│   └── src/test/java/                 # 🧪 Testes unitários das regras
└── frontend/                          # 📁 Aplicação React + Vite
    ├── index.html
    ├── package.json                   # 📦 Dependências e scripts
    ├── vite.config.js                 # ⚙️ Proxy /api para o back-end
    ├── .env.example                   # 🧩 Variáveis do front-end
    └── src/
        ├── main.jsx                   # 🎬 Montagem da aplicação
        ├── App.jsx                    # 🧭 Sessão e roteamento por papel
        ├── api.js                     # 🔌 Cliente HTTP e credenciais
        ├── styles.css                 # 🎨 Estilos
        └── pages/                     # 📄 Telas: login, aluno, professor e secretaria
```

---

## 🎥 Demonstração

_Capturas de tela ainda não adicionadas._ Para incluir, salve as imagens em `docs/` e referencie-as aqui, por exemplo `![Tela de matrícula](docs/matricula.png)`.

---

## 🧪 Testes

### Testes unitários (back-end)

As regras de matrícula (RN01 a RN04), o encerramento de período (RN03) e a política de senha são cobertos por testes com Mockito.

```bash
cd backend
mvn test
```

*Ferramenta utilizada: JUnit 5 e Mockito (incluídos no `spring-boot-starter-test`).*

### Build do front-end

```bash
cd frontend
npm run build
```

Ainda não há testes end-to-end.

---

## 🔗 Documentações utilizadas

* 📖 **Back-end:** [Spring Boot Reference](https://docs.spring.io/spring-boot/index.html)
* 📖 **Segurança:** [Spring Security Reference](https://docs.spring.io/spring-security/reference/index.html)
* 📖 **Banco de dados:** [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/index.html) e [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
* 📖 **Front-end:** [React](https://react.dev/) e [Vite](https://vite.dev/guide/)
* 📖 **Padrão de mensagens:** [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | :octocat: GitHub | 📤 Contato |
|---------|-----------------|-----------|
| Francisco de Castro Côrtes Netto | _a preencher_ | _a preencher_ |

---

## 🤝 Contribuição

1.  Crie uma branch para a sua mudança (`git checkout -b feat/minha-mudanca`).
2.  Faça commits no padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/) (`git commit -m 'feat: adiciona cancelamento de matrícula'`).
3.  Envie a branch (`git push origin feat/minha-mudanca`).
4.  Abra um **Pull Request** descrevendo a mudança e como testá-la.

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.pucminas.br/) — pelo apoio acadêmico.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) — pelo material da disciplina DIAW e pelo template de README.

---

## 📄 Licença

Este projeto é distribuído sob a **Licença MIT**. Veja o arquivo [LICENSE](./LICENSE).
