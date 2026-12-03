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

## Regras de Negócio Identificadas e Não Implementadas

Além das regras implementadas no código, identificamos outras regras importantes para o uso real do sistema na universidade que ficaram fora do escopo desta entrega:

1. **Integração com o login institucional:** o usuário deve acessar o sistema utilizando o login provido pelo sistema universitário (como o SIGAA), em vez de um cadastro local separado.
2. **Vinculação oficial a Departamentos:** todo espaço deve estar vinculado a um departamento cadastrado na instituição, centralizando suas regras de funcionamento e responsáveis.
3. **Respeito ao horário de funcionamento:** o usuário só pode solicitar reserva para um espaço se o período escolhido estiver dentro do horário de funcionamento do departamento responsável (desconsiderando feriados e recessos).
4. **Conclusão mediante entrega da chave por Servidor:** a transição da reserva para `CONCLUIDA` deve ser feita por um usuário com vínculo de Servidor (técnico-administrativo) no momento da devolução da chave do espaço.
5. **Aprovação automática para professor no próprio laboratório:** um professor vinculado a um laboratório deve poder reservá-lo diretamente como `ATIVA`, sem precisar passar pela fila de análise de um administrador.
6. **Escopo administrativo por Departamento:** um administrador deve ter permissão para aprovar reservas, gerenciar espaços e avaliar bloqueios apenas referentes ao departamento ao qual está vinculado.

## Situações de Risco e Análise de Impacto

Com base nos estudos de caso vistos em sala, levantamos cinco cenários de risco ligados ao funcionamento atual do sistema:

### 1. Aprovação simultânea de reservas no mesmo horário (Race Condition)
- **Situação:** Dois administradores acessam a lista de reservas pendentes ao mesmo tempo e aprovam solicitações diferentes para o mesmo espaço no mesmo horário. Algo parecido pode ocorrer se a rotina automática `concluirReservasFinalizadas()` rodar no mesmo instante em que um administrador registra uma falta ou cancelamento na mesma reserva.
- **Problema:** Em `ReservaService.aprovar()`, o sistema primeiro consulta se há conflito com reservas `ATIVA` e só depois salva a aprovação. Se duas requisições rodarem juntas, as duas podem passar pela verificação antes de a primeira gravar no banco.
- **Impacto:** Duas pessoas acabam com reservas ativas para a mesma sala no mesmo horário, ou o estado final da reserva é sobrescrito (por exemplo, virando `CONCLUIDA` em vez de registrar o bloqueio por falta).
- **Mitigação:** Usar controle de concorrência no banco ao aprovar reservas, como travar o registro do espaço na transação (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) ou versionamento otimista (`@Version`) em `Reserva`, garantindo que a segunda operação falhe e precise reavaliar o horário.
- **Classes envolvidas:** `ReservaService`, `Reserva`, `Espaco`, `BloqueioService`, `ReservaConflitanteException`.

### 2. Falhas de permissão e acesso indevido (Autenticação x Autorização)
- **Situação:** Um usuário comum sem vínculo válido entra na tela de perfil e cadastra um vínculo de aluno para si mesmo, ganhando permissão para reservar salas e auditórios. Outro cenário é um administrador ter o perfil revogado enquanto ainda está com a sessão aberta no navegador, ou alguém tentar adivinhar senhas repetidamente na tela de login.
- **Problema:** Apesar de o projeto já usar Spring Security com senhas criptografadas (`BCrypt`), CSRF e validação em `UsuarioAtual`, o cadastro de vínculo de aluno aceita que o próprio usuário informe qualquer matrícula sem checagem externa. Além disso, a sessão HTTP dura 30 minutos e não é derrubada na hora caso um admin seja revogado, e o login não limita tentativas seguidas.
- **Impacto:** Pessoas sem direito podem reservar espaços da universidade e, em caso de conta administrativa comprometida ou revogada, alguém pode aprovar reservas indevidas, nomear outros administradores ou revogar bloqueios.
- **Mitigação:** Deixar o cadastro e a validação de vínculos apenas sob responsabilidade de administradores (ou integrado ao SIGAA), invalidar a sessão do usuário quando o perfil de administrador for revogado e limitar a quantidade de tentativas erradas no login.
- **Classes envolvidas:** `SecurityConfig`, `AuthController`, `UsuarioAtual`, `UsuarioController`, `UsuarioService`, `PerfilAdministrador`, `VinculoAluno`.

### 3. Pedidos duplicados por clique duplo ou falha de rede (Idempotência)
- **Situação:** Com a internet lenta, o usuário clica duas vezes no botão de solicitar reserva (ou o navegador reenvia a requisição após demora na resposta), enviando o mesmo pedido duas vezes seguidas.
- **Problema:** O método `ReservaService.solicitar()` verifica conflitos apenas contra reservas já `ATIVA`. Como a primeira solicitação entra como `EM_ANALISE`, a segunda passa sem bloqueio e cria uma reserva repetida no banco.
- **Impacto:** A fila do administrador fica cheia de pedidos duplicados, gerando retrabalho e confusão caso um pedido seja aprovado e a cópia seja recusada.
- **Mitigação:** Impedir em `ReservaService.solicitar()` que o mesmo usuário abra duas reservas `EM_ANALISE` sobrepostas para o mesmo espaço e usar uma chave de idempotência por requisição para ignorar envios repetidos.
- **Classes envolvidas:** `ReservaController`, `ReservaService`, `Reserva`, `SituacaoReserva`.

### 4. Inconsistência entre espaço, reserva e bloqueio (ACID do Banco)
- **Situação:** Um espaço possui duas reservas ativas em horários diferentes e uma delas é concluída ou cancelada (podendo gerar bloqueio se o cancelamento for em cima da hora).
- **Problema:** A classe `Espaco` usa um único campo booleano `reservado`. Quando uma reserva termina ou é cancelada, `liberarEspaco()` marca `reservado = false`, mesmo que ainda exista outra reserva `ATIVA` agendada para o mesmo espaço. Além disso, operações que mexem em várias tabelas ao mesmo tempo (`Reserva`, `Espaco` e `Bloqueio`) dependem de transações bem fechadas para não salvar apenas metade da operação em caso de erro.
- **Impacto:** O atributo `reservado` pode indicar que um espaço está livre quando ainda há reservas ativas nele, e uma falha no meio de um cancelamento tardio ou falta poderia atualizar a reserva sem gravar o bloqueio de 30 dias.
- **Mitigação:** Garantir que todas as operações compostas rodem de forma atômica dentro de `@Transactional` e trocar o controle pelo booleano `Espaco.reservado` por uma consulta direta às reservas `ATIVA` naquele intervalo de tempo.
- **Classes envolvidas:** `Espaco`, `Reserva`, `Bloqueio`, `SolicitacaoDesbloqueio`, `ReservaService`, `BloqueioService`, `EspacoRepository`.

### 5. Lentidão em horários de pico (Testes de Carga)
- **Situação:** No começo do semestre ou em semanas de eventos na UFRN, muitos alunos e professores acessam o sistema ao mesmo tempo para buscar salas e pedir reservas, enquanto administradores abrem as abas de bloqueios e bolsas.
- **Problema:** As listagens de espaços, usuários e reservas não têm paginação e retornam todos os registros de uma vez. No frontend, as telas `AdminBloqueiosPage` e `AdminBolsasPage` primeiro listam todos os usuários e depois fazem uma chamada separada à API para cada usuário (efeito N+1). Além disso, o banco H2 em arquivo trava facilmente quando muitas pessoas gravam dados ao mesmo tempo.
- **Impacto:** As telas ficam lentas conforme o número de usuários cresce, o servidor recebe um volume alto de requisições desnecessárias e o banco H2 pode dar erro de timeout em gravações simultâneas.
- **Mitigação:** Rodar testes de carga (como JMeter ou k6) para medir os gargalos, adicionar paginação (`Pageable`) e índices nas consultas de reserva, criar endpoints que já devolvam todos os bloqueios e vínculos em uma única chamada e trocar o H2 em arquivo por um banco como PostgreSQL em produção.
- **Classes envolvidas:** `EspacoController`, `EspacoService`, `ReservaController`, `BloqueioController`, `UsuarioController`, `AdminBloqueiosPage`, `AdminBolsasPage`.
