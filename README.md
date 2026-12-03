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

Com base nos estudos de caso discutidos na disciplina, foram identificadas cinco situações que podem impactar o funcionamento do Sistema de Reserva de Espaços Universitários na arquitetura atual:

### 1. Aprovação simultânea de reservas conflitantes e disputa com encerramento agendado (Race Condition)
- **Situação:** Dois administradores acessam `AdminReservasPage` ao mesmo tempo e aprovam solicitações distintas para a mesma `SalaDeAula` (ou `Auditorio`) no mesmo intervalo de horário; ou a rotina periódica `ReservaService.concluirReservasFinalizadas()` (`@Scheduled` a cada 60 segundos) executa no mesmo instante em que um administrador aciona `BloqueioService.registrarNaoComparecimento()` ou `ReservaService.cancelar()` sobre a mesma reserva ativa.
- **Problema:** O método `ReservaService.aprovar()` executa primeiro `verificarConflitoAtivo()`, consultando reservas com `SituacaoReserva.ATIVA`, e somente depois chama `admin.aprovarSolicitacao(reserva)` e `reservas.save(reserva)`. Sem controle de concorrência no registro de `Espaco` ou `Reserva`, duas transações simultâneas passam pela checagem antes do *commit*. De forma análoga, como `Reserva` não possui controle de versão otimista, a rotina agendada e uma ação administrativa concorrente podem sobrescrever a transição de estado da mesma reserva.
- **Impacto:** Duas turmas ou eventos ficam com reservas ativas sobrepostas no mesmo espaço físico, ou uma falta registrada pelo administrador pode ser sobrescrita como `CONCLUIDA`, eliminando o bloqueio esperado.
- **Mitigação:** Aplicar *lock* pessimista (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) ao carregar o `Espaco` em `ReservaService.aprovar()` e adicionar controle de versão otimista (`@Version`) na entidade `Reserva`, garantindo que a transação concorrente seja rejeitada (`ReservaConflitanteException` / `OptimisticLockingFailureException`) e reavaliada contra o estado mais recente.
- **Classes envolvidas:** `ReservaService`, `Reserva`, `Espaco`, `BloqueioService`, `PerfilAdministrador`, `ReservaConflitanteException`.

### 2. Escalada de privilégios por auto-vínculo, sessão administrativa desatualizada e engenharia social (Autenticação x Autorização)
- **Situação:** Um usuário autenticado sem vínculo acadêmico ativo (ou com vínculo expirado) acessa a tela `PerfilPage` e cadastra para si mesmo um novo `VinculoAluno` via `POST /api/usuarios/{id}/vinculos/aluno`; ou um administrador tem seu `PerfilAdministrador` revogado enquanto sua `HttpSession` de 30 minutos ainda está válida, ou ainda tem a senha inicial cadastrada em `AdminUsuariosPage` comprometida por engenharia social ou tentativas repetidas em `POST /api/auth/login`.
- **Problema:** Embora o sistema já utilize Spring Security com senhas protegidas por `BCryptPasswordEncoder` (`PasswordConfig`), proteção CSRF (`SecurityConfig`) e revalidação de identidade via `UsuarioAtual`, ainda existem três vetores entre autenticação e autorização: (1) `POST /api/usuarios/{id}/vinculos/aluno` exige apenas `atual.exigirProprioOuAdmin(id)` e não valida a matrícula contra uma base institucional, permitindo auto-habilitação para reservar `SalaDeAula` e `Auditorio`; (2) `SecurityConfig` atribui `ROLE_ADMIN` na criação da sessão e não invalida sessões existentes quando um administrador é revogado; e (3) `POST /api/auth/login` é público (`permitAll()`) sem limitação de taxa (*rate limiting*) contra força bruta, enquanto usuários são criados por administradores com senha inicial compartilhada manualmente.
- **Impacto:** Usuários inelegíveis obtêm acesso indevido a reservas de espaços; contas administrativas comprometidas permitem aprovar reservas irregulares, nomear novos administradores (`POST /api/usuarios/{id}/administrador`) ou revogar bloqueios via `SolicitacaoDesbloqueioController`.
- **Mitigação:** Restringir o cadastro e validação de `VinculoAluno` a administradores ou integração institucional (como SIGAA), invalidar sessões ativas no `SessionRegistry` ao revogar um `PerfilAdministrador`, aplicar *rate limiting* e bloqueio temporário em `AuthController.login()` e exigir troca obrigatória da senha inicial no primeiro acesso.
- **Classes envolvidas:** `SecurityConfig`, `AuthController`, `PasswordConfig`, `UsuarioAtual`, `UsuarioController`, `UsuarioService`, `PerfilAdministrador`, `VinculoAluno`.

### 3. Criação de reservas e registros duplicados por clique duplo ou reenvio de rede (Idempotência)
- **Situação:** Um usuário solicita uma reserva em `NovaReservaPage` em uma conexão instável e aciona duas vezes o envio (ou ocorre *retry* de rede após *timeout*), disparando duas requisições `POST /api/reservas` idênticas; ou um administrador reenvia sem perceber um cadastro em `AdminEspacosPage` (`POST /api/espacos`) ou `AdminUsuariosPage` (`POST /api/usuarios`).
- **Problema:** `ReservaService.solicitar()` chama `verificarConflitoAtivo()`, que verifica sobreposição exclusivamente contra reservas na situação `SituacaoReserva.ATIVA`. Como a primeira solicitação nasce em `SituacaoReserva.EM_ANALISE`, a segunda passa sem erro e gera um registro duplicado. Já `UsuarioService.cadastrar()` resolve colisões de login acrescentando sufixos numéricos (`gabriel.ferreira2`) e `EspacoService.cadastrar()` não verifica chave de idempotência, criando registros repetidos caso o cliente reenvie a mesma requisição.
- **Impacto:** Poluição da fila de análise em `AdminReservasPage` (`GET /api/reservas/em-analise`), risco de aprovação de uma solicitação e rejeição da cópia idêntica (confundindo o solicitante), além de duplicação acidental de contas ou espaços no banco.
- **Mitigação:** Adotar um cabeçalho `Idempotency-Key` gerado pelo cliente HTTP (`frontend/src/services/api.ts`) e armazenado temporariamente no backend para devolver a resposta da primeira execução em caso de reenvio, combinado com uma regra em `ReservaService.solicitar()` que impeça o mesmo `Usuario` de manter duas solicitações `EM_ANALISE` sobrepostas para o mesmo `Espaco`.
- **Classes envolvidas:** `ReservaController`, `ReservaService`, `Reserva`, `SituacaoReserva`, `UsuarioService`, `EspacoService`.

### 4. Inconsistência entre disponibilidade do espaço, reservas ativas e operações compostas (ACID do Banco e Transações)
- **Situação:** Um espaço possui duas reservas `ATIVA` em horários distintos e a primeira é encerrada pela rotina `ReservaService.concluirReservasFinalizadas()`, concluída em `ReservaService.concluir()` ou cancelada em `ReservaService.cancelar()` (podendo ainda gerar `Bloqueio` caso o cancelamento ocorra a menos de 24 horas do início); ou ocorre uma falha no meio de uma operação que grava múltiplas entidades (`Reserva`, `Espaco`, `Bloqueio` e `SolicitacaoDesbloqueio`).
- **Problema:** A entidade `Espaco` mantém a flag booleana única `reservado`, alterada por `reservarEspaco()` e `liberarEspaco()`. Ao concluir, cancelar ou registrar falta em uma reserva, `liberarEspaco()` define `reservado = false` mesmo existindo outra reserva `ATIVA` futura para o mesmo espaço, violando a **Consistência** (C do ACID) entre `Espaco` e `Reserva`. Além disso, `UsuarioService.cadastrar()` não é anotado com `@Transactional` (embora execute `saveAndFlush` em loop), e falhas futuras em integrações externas (como disparo de e-mails) dentro de métodos transacionais de `ReservaService`, `BloqueioService` ou `SolicitacaoDesbloqueioService` quebrariam a **Atomicidade** caso não sejam desacopladas.
- **Impacto:** Espaços com reservas ativas futuras aparecem como livres no atributo `reservado`, comprometendo consultas como `EspacoRepository.findByReservadoFalse()`, enquanto falhas parciais em fluxos compostos podem deixar estados divergentes entre reserva, bloqueio e contestação.
- **Mitigação:** Substituir a dependência do booleano `Espaco.reservado` pela consulta de disponibilidade baseada nos intervalos das reservas `ATIVA` em `ReservaRepository` (ou recalculá-lo atomicamente dentro da mesma transação), assegurar `@Transactional(rollbackFor = Exception.class)` nas operações compostas de serviço e, ao evoluir para notificações externas, adotar o padrão *Transactional Outbox* / *Saga* para manter consistência eventual segura.
- **Classes envolvidas:** `Espaco`, `Reserva`, `Bloqueio`, `SolicitacaoDesbloqueio`, `ReservaService`, `BloqueioService`, `SolicitacaoDesbloqueioService`, `EspacoRepository`.

### 5. Degradação de desempenho por padrão N+1 no frontend, consultas sem paginação e contenção no H2 (Testes de Carga)
- **Situação:** Em períodos de pico acadêmico (início de semestre ou grandes eventos na UFRN), dezenas de usuários consultam espaços e reservas simultaneamente enquanto administradores abrem os painéis `AdminBloqueiosPage` e `AdminBolsasPage`.
- **Problema:** O backend apresenta consultas sem paginação (`EspacoController.listar()` usa `findAll()` e filtra em memória; `UsuarioController.listar()` e `ReservaController` retornam listas completas). No frontend, há um gargalo explícito de requisições **N+1**: `AdminBloqueiosPage` carrega todos os usuários e dispara uma requisição `GET /api/bloqueios/usuario/{id}` para cada um em `Promise.all`, e `AdminBolsasPage` repete o padrão chamando `GET /api/usuarios/{id}/vinculos` para cada usuário cadastrado. Somado a isso, a persistência em H2 em modo arquivo (`jdbc:h2:file:./data/reserva-espacos`) sofre forte contenção de bloqueios (*locks*) sob escritas concorrentes de reservas, bloqueios e da rotina `@Scheduled`.
- **Impacto:** Com o crescimento da base de usuários e reservas, abrir telas administrativas dispara centenas de chamadas HTTP simultâneas, elevando a latência, esgotando o *pool* de conexões/threads do servidor e causando erros de *lock timeout* no arquivo do H2.
- **Mitigação:** Executar testes de carga (k6 ou JMeter) simulando acessos concorrentes de alunos e administradores; criar endpoints agregados no backend (como listagem global paginada de bloqueios e de vínculos ativos de aluno) eliminando o padrão N+1 no frontend; aplicar paginação (`Pageable`) e filtragem via consultas JPA/índices compostos (`espaco_id`, `situacao`, `inicio_reserva`, `fim_reserva`); e migrar de H2 em arquivo para PostgreSQL em ambiente de produção.
- **Classes envolvidas:** `EspacoController`, `EspacoService`, `ReservaController`, `BloqueioController`, `UsuarioController`, `AdminBloqueiosPage` (`frontend`), `AdminBolsasPage` (`frontend`).
