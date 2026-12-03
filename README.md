# Reserva de Espaços Universitários

Sistema web para gerenciamento e reserva de espaços universitários, como salas de aula, auditórios e laboratórios. Projeto da disciplina Linguagens de Programação II da UFRN.

**Instituição:** Universidade Federal do Rio Grande do Norte (UFRN)  
**Disciplina:** Linguagens de Programação II  
**Docente:** Jerffeson Gomes Dutra  
**Repositório:** <https://github.com/GabsFerrarii/projeto-final-lp2>

**Integrantes:**

- Gabriel Ferreira Cavalcante - Matrícula: 20250035736
- Joamerson Islan Santos Amaral - Matrícula: 20250039083
- Jordson Albino Galvão Tavares - Matrícula: 20250023566
- Sergio Victor dos Santos Dantas - Matrícula: 20250039655

## Estado atual

O repositório contém uma API Spring Boot com autenticação, persistência JPA, regras de reservas, usuários, espaços, vínculos acadêmicos, bolsas e bloqueios. O frontend React oferece páginas para usuários e administração integradas à API. O projeto segue em desenvolvimento; requisitos, regras e entregas que ainda não foram enviados estão descritos como pendentes, sem pressupor decisões futuras.

## Tecnologias

- **Backend:** Java 21, Spring Boot 4.2.0, Spring MVC, Spring Data JPA, Spring Security, H2 e Maven Wrapper.
- **Frontend:** React 19, TypeScript, Vite e Bun (npm também é compatível).

## Estrutura do repositório

```text
.
├── backend/
│   ├── src/main/java/br/ufrn/lp2/reservaespacos/
│   │   ├── config/       # Inicialização de dados de desenvolvimento
│   │   ├── controller/   # Endpoints REST e tratamento de erros
│   │   ├── domain/       # Entidades e regras do domínio
│   │   ├── exception/    # Exceções da aplicação
│   │   ├── repository/   # Acesso JPA aos dados
│   │   ├── security/     # Autenticação, autorização e CSRF
│   │   └── service/      # Casos de uso e transações
│   ├── src/test/         # Testes de domínio, integração e controllers
│   └── data/             # Arquivo local do banco H2
├── frontend/
│   └── src/
│       ├── components/   # Layout e componentes compartilhados
│       ├── pages/        # Páginas de usuário e administração
│       ├── routing/      # Navegação por pathname
│       └── services/     # Cliente HTTP, sessão e carregamento de dados
├── docs/
│   ├── DIAGRAMA-DE-CLASSES.mmd
│   └── VISAO-DO-PROJETO.md
├── PRODUCT.md        # Contexto do produto e usuários
└── DESIGN.md         # Direção visual e tokens da interface
```

## Executar localmente

É necessário ter JDK 21 para o backend e Bun ou Node.js com npm para o frontend. Inicie o backend em um terminal:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No Windows/PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

O perfil `dev` ativa o esquema JPA com atualização, o console H2 local e a configuração de desenvolvimento. O backend escuta em `127.0.0.1:8080`. Para criar automaticamente um administrador de desenvolvimento, configure `app.dev.admin.senha` com uma senha de pelo menos oito caracteres (por exemplo, como propriedade Spring) antes de iniciar. O login é emitido no log pelo serviço de cadastro.

Em outro terminal, inicie a interface:

```bash
cd frontend
bun install --frozen-lockfile
bun run dev
```

O projeto também pode ser iniciado com npm:

```bash
cd frontend
npm ci
npm run dev
```

O Vite encaminha chamadas `/api` para `http://127.0.0.1:8080`. Abra o endereço local exibido pelo Vite.

## Documentação

Consulte [docs/VISAO-DO-PROJETO.md](docs/VISAO-DO-PROJETO.md) para a arquitetura, os módulos existentes, os fluxos cobertos e os pontos ainda em aberto. Os nomes-base dos arquivos Markdown usam letras maiúsculas; a extensão `.md` fica em minúsculas.

## Situações de Risco e Análise de Impacto

Com base nos estudos de caso discutidos na disciplina, foram identificadas cinco situações que podem impactar o funcionamento do Sistema de Reserva de Espaços Universitários:

### 1. Aprovação simultânea de reservas conflitantes (Race Condition)
- **Situação:** Dois administradores acessam a fila de reservas em análise ao mesmo tempo e clicam em aprovar para duas solicitações distintas referentes à mesma `SalaDeAula` (ou `Auditorio`) no mesmo intervalo de data e horário.
- **Problema:** O método `ReservaService.aprovar()` executa primeiro `verificarConflitoAtivo()`, consultando se já existe alguma reserva com `SituacaoReserva.ATIVA` no período, e somente depois invoca `admin.aprovarSolicitacao(reserva)` e `reservas.save(reserva)`. Entre a consulta e o *commit* da primeira transação, a segunda requisição também lê que o espaço está livre e avança para a aprovação.
- **Impacto:** Duas turmas ou eventos acabam com reservas ativas para o mesmo espaço e horário, gerando choque físico de utilização e obrigando o cancelamento manual de uma das atividades em cima da hora.
- **Mitigação:** Aplicar controle de concorrência com *lock* pessimista (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) ao carregar o registro de `Espaco` durante `ReservaService.aprovar()` (ou controle de versão otimista com `@Version` em `Espaco`/`Reserva`), garantindo que a segunda transação reavalie os horários já persistidos e seja rejeitada com `ReservaConflitanteException` (HTTP 409).
- **Classes envolvidas:** `ReservaService`, `Reserva`, `Espaco`, `PerfilAdministrador`, `ReservaConflitanteException`.

### 2. Uso indevido de perfil administrativo por manipulação de identificador (Autenticação x Autorização e Escalada de Privilégios)
- **Situação:** Um usuário com vínculo apenas de aluno consulta a listagem de usuários, descobre o UUID de um administrador ativo e envia uma requisição direta para `POST /api/reservas/{id}/aprovar` ou `POST /api/solicitacoes-desbloqueio/{id}/avaliar` informando o UUID do administrador no corpo JSON.
- **Problema:** Os controllers (`ReservaController` e `SolicitacaoDesbloqueioController`) confiam nos campos `administradorId` e `usuarioId` enviados pelo cliente no payload da requisição, em vez de derivar a identidade de uma sessão autenticada no servidor. Além disso, a entidade `Usuario` armazena o atributo `senha` sem *hash* criptográfico e o endpoint `GET /api/usuarios` expõe quais usuários possuem `administradorAtivo = true`.
- **Impacto:** Ocorre escalada de privilégios (falha de controle de acesso / IDOR): um aluno pode aprovar reservas próprias sem autorização, cancelar reservas de terceiros ou revogar o próprio `Bloqueio` simulando ser um `PerfilAdministrador`.
- **Mitigação:** Implementar autenticação real no servidor (Spring Security com token JWT assinado ou sessão *stateful*) com senhas protegidas por *hash* forte (BCrypt), remover `usuarioId` e `administradorId` do corpo das requisições passando a obter o usuário autenticado exclusivamente pelo contexto de segurança do backend, restringir a listagem de usuários a administradores e lançar `OperacaoNaoPermitidaException` (HTTP 403) para qualquer perfil sem permissão.
- **Classes envolvidas:** `Usuario`, `PerfilAdministrador`, `UsuarioController`, `ReservaController`, `ReservaService`, `SolicitacaoDesbloqueioController`, `SolicitacaoDesbloqueioService`, `OperacaoNaoPermitidaException`.

### 3. Criação de reservas duplicadas por clique duplo ou reenvio de rede (Idempotência)
- **Situação:** Um aluno ou professor solicita a reserva de um laboratório pelo frontend em uma conexão instável e clica duas vezes no botão de confirmação (ou o cliente HTTP realiza *retry* automático após *timeout*), disparando duas requisições `POST /api/reservas` idênticas em sequência.
- **Problema:** O método `ReservaService.solicitar()` chama `verificarConflitoAtivo()`, que verifica conflitos apenas contra reservas já na situação `SituacaoReserva.ATIVA`. Como a primeira solicitação é salva com `SituacaoReserva.EM_ANALISE`, a segunda requisição passa por todas as validações sem bloqueio e persiste uma segunda instância de `Reserva` com os mesmos dados.
- **Impacto:** Poluição da fila de análise dos administradores (`GET /api/reservas/em-analise`), retrabalho na triagem de pedidos repetidos e risco de um administrador aprovar uma solicitação e rejeitar a duplicata, confundindo o solicitante sobre o status real do pedido.
- **Mitigação:** Adotar uma chave de idempotência (`Idempotency-Key`) enviada no cabeçalho HTTP e armazenada no backend para retornar o resultado da primeira criação caso o mesmo pedido seja reenviado, combinada com uma verificação no `ReservaService.solicitar()` que impeça o mesmo `Usuario` de abrir duas reservas `EM_ANALISE` sobrepostas para o mesmo `Espaco`.
- **Classes envolvidas:** `ReservaController`, `ReservaService`, `Reserva`, `SituacaoReserva`, `Usuario`, `Espaco`.

### 4. Inconsistência entre reserva, bloqueio e disponibilidade do espaço em operações compostas (ACID do Banco e Transações)
- **Situação:** Um usuário cancela uma reserva ativa a menos de 24 horas do início em `ReservaService.cancelar()` (o que precisa cancelar a `Reserva`, liberar o `Espaco` e criar um `Bloqueio` de penalidade), ou um administrador registra falta em `BloqueioService.registrarNaoComparecimento()`, ocorrendo uma falha de persistência ou divergência de estado entre entidades no meio da operação.
- **Problema:** As operações modificam múltiplas entidades interligadas (`Reserva`, `Espaco`, `Bloqueio` e `SolicitacaoDesbloqueio`). Caso uma etapa falhe sem reversão atômica, o banco pode gravar o cancelamento sem registrar o bloqueio (ou vice-versa). Adicionalmente, `Espaco` mantém um booleano único `reservado` alterado por `reservarEspaco()` e `liberarEspaco()`: ao cancelar ou concluir uma reserva, `liberarEspaco()` define `reservado = false` mesmo quando existem outras reservas `ATIVA` agendadas para o mesmo espaço em outros horários.
- **Impacto:** Quebra das propriedades ACID (especialmente atomicidade e consistência): usuários faltosos escapam da penalidade de 30 dias, bloqueios órfãos ficam vinculados a reservas ainda ativas, ou um espaço aparece como livre no atributo `reservado` apesar de possuir reservas ativas válidas.
- **Mitigação:** Garantir execução estritamente atômica com `@Transactional(rollbackFor = Exception.class)` nos métodos compostos de `ReservaService`, `BloqueioService` e `SolicitacaoDesbloqueioService`, adicionar restrições de integridade no banco (como a unicidade de `reserva_id` em `Bloqueio`) e substituir o uso da flag booleana `Espaco.reservado` pela verificação de disponibilidade baseada nos intervalos das reservas `ATIVA`. Caso o sistema passe a disparar notificações externas (como e-mail), aplicar o padrão *Transactional Outbox* / *Saga* para manter consistência sem acoplar chamadas de rede à transação do banco.
- **Classes envolvidas:** `ReservaService`, `BloqueioService`, `SolicitacaoDesbloqueioService`, `Reserva`, `Bloqueio`, `SolicitacaoDesbloqueio`, `Espaco`.

### 5. Degradação de desempenho e travamento em picos de acesso no início do semestre (Testes de Carga)
- **Situação:** Na primeira semana de aulas ou durante grandes eventos acadêmicos da UFRN, centenas de alunos e professores acessam o sistema simultaneamente para consultar espaços disponíveis e enviar solicitações de reserva.
- **Problema:** O endpoint `EspacoController.listar()` consulta a tabela inteira via `EspacoService.listar()` (`findAll()`) sem paginação e aplica filtros de departamento e capacidade em memória, enquanto `ReservaController` lista todas as reservas de um usuário ou espaço sem limite de registros. Somado a isso, o backend utiliza H2 embarcado em modo arquivo (`jdbc:h2:file:./data/reserva-espacos`), que possui alta contenção de bloqueios (*locks*) quando muitas escritas concorrentes ocorrem em `Reserva` e `Bloqueio`.
- **Impacto:** Aumento brusco da latência nas respostas da API, erro de *lock timeout* nas gravações simultâneas no arquivo do H2, consumo elevado de memória JVM ao serializar listas grandes em JSON e indisponibilidade temporária do sistema no momento em que ele é mais necessário.
- **Mitigação:** Executar testes de carga periódicos (com ferramentas como k6 ou JMeter) simulando acessos concorrentes de leitura e reserva; implementar paginação (`Pageable`) e filtragem diretamente nas consultas JPA em `EspacoService` e `ReservaService`; criar índices compostos nas colunas mais consultadas (`espaco_id`, `situacao`, `inicio_reserva`, `fim_reserva`); e, para ambiente de produção, migrar o banco de dados de H2 em arquivo para um SGBD cliente-servidor voltado a alta concorrência (como PostgreSQL) com *pool* de conexões ajustado.
- **Classes envolvidas:** `EspacoController`, `EspacoService`, `Espaco`, `ReservaController`, `ReservaService`, `Reserva`, `BloqueioService`.
