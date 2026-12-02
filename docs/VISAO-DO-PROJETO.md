# Visão do Projeto

## 1. Identificação

**Sistema:** Reserva de Espaços Universitários  
**Instituição:** Universidade Federal do Rio Grande do Norte (UFRN)  
**Disciplina:** Linguagens de Programação II  
**Docente:** Jerffeson Gomes Dutra  
**Integrantes:** Gabriel Ferreira, Jordson Albino, Joamerson Islan e Sérgio Dantas.

## 2. Propósito e estado

O sistema apoia o cadastro e a consulta de espaços universitários, além da solicitação e administração de reservas. O código já contém uma aplicação web funcional em desenvolvimento, dividida em frontend e API. A descrição abaixo registra o que está presente no repositório; ela não substitui os requisitos finais da disciplina. Itens futuros permanecem em aberto até o grupo enviar as definições que faltam.

## 3. Arquitetura

O repositório tem duas aplicações integradas:

- **Backend:** aplicação Java/Spring Boot. Controllers REST recebem requisições e convertem respostas; services implementam casos de uso e transações; repositories usam Spring Data JPA; `domain` concentra entidades e regras; `security` configura autenticação, autorização e proteção CSRF.
- **Frontend:** aplicação React e TypeScript servida pelo Vite. `pages` contém as telas, `components` os elementos compartilhados, `services` o cliente HTTP e contexto de autenticação, e `routing` a navegação baseada no pathname.
- **Persistência:** H2 em arquivo (`backend/data/reserva-espacos`), com caminho relativo ao diretório `backend` quando o Maven é executado a partir dele.

Não há biblioteca de roteamento dedicada no frontend: as rotas são selecionadas em `App.tsx`. A configuração do Vite encaminha `/api` para `127.0.0.1:8080` durante o desenvolvimento.

## 4. Modelo de domínio implementado

- **Espaços:** classe base `Espaco` e especializações `SalaDeAula`, `Auditorio` e `Laboratorio`, cada uma com atributos próprios e critérios de elegibilidade para reserva.
- **Usuários e vínculos:** `Usuario`, `VinculoAluno`, `VinculoProfessor` e `PerfilAdministrador`. Vínculos têm período e estado; professores podem ser associados a laboratórios.
- **Reservas:** associam solicitante e espaço, registram intervalo, quantidade de pessoas, situação e motivo de recusa. Situações incluem análise, ativa, recusada, cancelada, concluída e não comparecimento.
- **Bolsas:** associam vínculo de aluno a laboratório, com datas e estado de atividade.
- **Bloqueios e contestações:** `Bloqueio` registra penalidade decorrente de não comparecimento ou cancelamento tardio; `SolicitacaoDesbloqueio` registra contestação e avaliação administrativa.

As classes de domínio persistem com JPA. `Espaco` usa herança `JOINED`; enumerações de estado são armazenadas como texto.

## 5. Funcionalidades encontradas no código

### Usuário

- Autenticar, consultar a sessão e encerrar sessão.
- Listar e consultar espaços e verificar elegibilidade para reservá-los.
- Solicitar reserva, consultar reservas próprias e cancelar uma reserva permitida.
- Consultar e cadastrar vínculos, consultar bloqueios e enviar contestação de bloqueio.

### Administração

- Cadastrar e editar espaços.
- Cadastrar usuários e nomear administradores; consultar vínculos e associar professores a laboratórios pela área administrativa.
- Consultar solicitações de reserva, aprovar ou rejeitar, e concluir reservas.
- Associar ou inativar bolsas.
- Registrar não comparecimento e avaliar contestações de bloqueio.

O frontend inclui páginas para login, catálogo e detalhes de espaços, nova reserva, reservas próprias, perfil e as áreas administrativas de reservas, espaços, usuários, bolsas e bloqueios. Na tela de perfil, o usuário pode cadastrar o próprio vínculo de aluno. A API também possui operações que não aparecem necessariamente como ação de tela, como a conclusão de reserva e o cadastro de vínculo de professor. A área administrativa não oferece um ciclo completo de criação, edição e inativação de vínculos.

## 6. Organização da API

Os controllers expõem estes grupos de endpoints sob `/api`:

| Grupo | Responsabilidade |
| --- | --- |
| `/health` | Estado básico da API |
| `/auth` | Token CSRF, login, sessão atual e logout |
| `/usuarios` | Usuários, vínculos e perfis administrativos |
| `/espacos` | Consulta, cadastro, atualização e elegibilidade |
| `/reservas` | Solicitação, consulta, análise, aprovação, rejeição, cancelamento e conclusão |
| `/bolsas` | Consulta e gestão de bolsas |
| `/bloqueios` | Consulta e registro de não comparecimento |
| `/solicitacoes-desbloqueio` | Contestação e avaliação de bloqueios |

As operações administrativas são protegidas por autoridade de administrador; outras operações exigem sessão autenticada e algumas também verificam se o usuário é titular do recurso. A configuração usa sessão HTTP e token CSRF para requisições de escrita.

## 7. Regras de negócio visíveis

- Uma reserva precisa ter intervalo válido e quantidade positiva que não ultrapasse a capacidade do espaço.
- Uma solicitação só é aceita se o usuário puder reservar aquele tipo de espaço e não houver bloqueio vigente.
- A solicitação inicia em análise. A aprovação verifica conflitos com reservas ativas para o mesmo espaço.
- A elegibilidade é específica por tipo: salas aceitam vínculo acadêmico ativo; auditórios aceitam vínculo ativo; laboratórios exigem bolsa ativa do aluno naquele laboratório ou vínculo de professor associado a ele.
- O cancelamento de reserva ativa pelo solicitante dentro do prazo aplicado pelo domínio pode gerar bloqueio. O padrão definido na entidade é de 30 dias.
- O backend agenda a conclusão de reservas ativas cujo horário final já passou, com intervalo e atraso inicial padrão de 60 segundos.
- Administradores podem registrar não comparecimento em reserva ativa, gerando bloqueio.

Estas regras descrevem o comportamento atual do código e podem mudar quando os requisitos finais forem enviados.

## 8. Como executar

### Backend

Requer JDK 21. Execute a partir de `backend/` para que o caminho relativo do H2 seja consistente:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

O perfil `dev` ativa `ddl-auto=update`, o console H2 em `/h2-console` e o inicializador de dados de desenvolvimento. Para criar administrador automaticamente, defina `app.dev.admin.senha` com pelo menos oito caracteres; o login gerado é informado no log. Sem essa propriedade, o inicializador não cria essa conta.

O perfil padrão desativa o console H2, escuta em `127.0.0.1:8080` e configura `ddl-auto=none`. Não há migrações de esquema versionadas identificadas no projeto, portanto a inicialização em ambiente que não seja `dev` depende de um esquema já preparado.

### Frontend

Requer Bun (ou Node.js e npm). Em outro terminal, a partir da raiz do projeto:

```bash
cd frontend
bun install --frozen-lockfile
bun run dev
```

O lockfile `frontend/bun.lock` mantém as versões instaladas pelo Bun. Também é possível usar npm:

```bash
cd frontend
npm ci
npm run dev
```

O script `bun run build` (ou `npm run build`) compila TypeScript e gera o bundle Vite. Também estão configurados scripts de lint, typecheck e formatação, que podem ser executados com `bun run lint` e `bun run typecheck` ou pelos comandos equivalentes do npm.

## 9. Testes existentes

`backend/src/test` contém testes de controllers, serviços, domínio, repositórios, configuração de dados e persistência H2. Os scripts do frontend definem typecheck, build e lint. Esta análise foi feita por leitura estática do repositório; os comandos de teste e build não foram executados.

## 10. Pendências para completar a documentação

O projeto está em andamento e ainda faltam definições que serão fornecidas pelo grupo. Ao recebê-las, esta documentação deve ser alinhada com os requisitos e as regras aprovados. Entre os pontos que a leitura do código por si só não resolve estão:

- critérios de aceitação, requisitos finais da disciplina e entregáveis esperados;
- regras definitivas de elegibilidade, conflito, antecedência, cancelamento e penalidade;
- decisão operacional para criação e evolução do esquema fora do perfil local de desenvolvimento;
- instruções finais de implantação, configuração de ambiente e publicação, caso façam parte da entrega.

Esta lista registra pontos sem confirmação nesta versão, não decisões já tomadas pelo grupo.

## 11. Reanálise conforme o diagrama atualizado

`docs/DIAGRAMA-DE-CLASSES.mmd` é a referência atual para o modelo de domínio. O código foi comparado com as classes, enums, associações, multiplicidades e operações descritas nele. A lista de tarefas enviada anteriormente é mais antiga; requisitos dela que não aparecem no diagrama estão marcados como pontos de escopo, não como divergências obrigatórias do modelo.

### Modelo de domínio

As **13 classes e os três enums** do diagrama têm correspondentes no backend (16 tipos ao todo). Estão presentes as hierarquias abstratas `Espaco` e `Vinculo`, suas especializações, os modelos de usuário, administrador, reserva, bolsa, bloqueio e solicitação de desbloqueio. As associações principais também aparecem no mapeamento JPA.

Há diferenças que precisam ser conciliadas se as multiplicidades e assinaturas do diagrama forem normativas:

| Elemento do diagrama | Implementação atual | Diferença |
| --- | --- | --- |
| `Espaco`–`Reserva`: cada espaço ligado a `0..1` reserva | `Reserva.espaco` é `@ManyToOne`; um espaço pode ter várias reservas no banco | A multiplicidade implementada é maior. Confirmar se o diagrama descreve só a reserva corrente ou também o histórico. |
| `Bloqueio`–`Reserva`: uma reserva pode aparecer ligada a `0..*` bloqueios | `Bloqueio.reserva` é `@OneToOne` com chave única | O banco permite no máximo um bloqueio por reserva. |
| `VinculoProfessor`–`Laboratorio`: cada vínculo de professor associado a `1..*` laboratórios | A relação `@ManyToMany` aceita lista vazia | A cardinalidade mínima não é imposta pela entidade nem pelo banco. |
| `Bolsa`–`VinculoAluno`: cada bolsa ligada a exatamente um vínculo de aluno | A associação é `@OneToOne`, mas não declara `optional = false`; o serviço administrativo valida aluno não nulo | O fluxo de serviço respeita o diagrama, mas a restrição não está garantida no mapeamento da entidade/banco. |
| `Espaco.reservarEspaco()` e `liberarEspaco()`; `Reserva.aprovar()` e `recusar()` aparecem públicos (`+`) | Os métodos Java são package-private | A visibilidade diverge do diagrama. |
| `Usuario.solicitarReserva()` e `cancelarReserva()`, e `Reserva.cancelar()`, aparecem com retorno `void` | Os dois métodos de `Usuario` retornam `Reserva` e `Optional<Bloqueio>`; `Reserva.cancelar()` retorna `Optional<Bloqueio>` | Os retornos diferentes permitem propagar a reserva criada e o bloqueio eventualmente gerado. Confirmar se o diagrama deve refletir isso. |
| `SolicitacaoDesbloqueio.acatar(admin, parecer = "")` mostra parecer opcional | O método Java recebe `parecer` obrigatoriamente | Se a omissão do parecer for comportamento esperado, criar uma sobrecarga ou atualizar o diagrama. |

O código também tem detalhes não desenhados no diagrama, como `Bloqueio.prazoPenalidadeDias`, o histórico de solicitações avaliadas por `PerfilAdministrador` e operações auxiliares de reativação/contestação. Esses elementos adicionais não indicam, por si só, incompatibilidade; o diagrama pode estar omitindo detalhes de implementação.

### Frontend: lista de tarefas anterior

O diagrama de classes não especifica telas ou interações, então estes itens continuam avaliados contra o código do frontend e a lista anterior. **Feito** indica que o fluxo principal está presente; **Parcial** indica que parte do escopo antigo não está implementada.

| # | Tarefa | Estado | Evidência / escopo a confirmar |
| --- | --- | --- | --- |
| 1 | Estrutura e layout principal, rotas, navegação e páginas base | Feito | Rotas, layout e navegação próprios; há páginas de usuário e administração. |
| 2 | Integração com a API, cliente HTTP, tipos e erros | Feito | Cliente centralizado, tipos TypeScript e tratamento de erros HTTP, CSRF e sessão expirada. |
| 3 | Autenticação, sessão e rotas protegidas | Feito | Login, logout, consulta de sessão e restrição de áreas de usuário/admin. |
| 4 | Componentes reutilizáveis para formulários, tabelas, modais, notificações e status | Parcial | Layout, links, carregamento e status da API são reutilizados; formulários/tabelas são locais às páginas e confirmações usam `prompt`/`confirm`, sem modais/notificações comuns. |
| 5 | Consulta de espaços, filtros e detalhes | Feito | Lista, filtros por tipo/texto e detalhes das três categorias. |
| 6 | Solicitação de reservas | Feito | Seleção de espaço, período e quantidade de pessoas. |
| 7 | Gerenciamento de espaços, cadastro, edição e desativação | Parcial na lista antiga | Cadastro e edição existem. O diagrama atualizado não modela desativação nem estado ativo/inativo; manter esse requisito depende de decisão do time. |
| 8 | Reservas do usuário, histórico e cancelamento | Feito | Lista com filtros de situação/período e cancelamento conforme situação. |
| 9 | Painel administrativo, reservas, usuários e vínculos | Parcial | Aprovação/rejeição, cadastro de usuários, nomeação de admins, consulta de vínculos e associação professor-laboratório; a tela não gerencia todas as operações de vínculo. |
| 10 | Bloqueios, pedido de desbloqueio e análise administrativa | Feito | Usuário consulta bloqueios e solicita desbloqueio; admin consulta bloqueios e avalia solicitações. |

### Backend: tarefas anteriores reconciliadas

Os itens de classes e enums da lista anterior estão implementados em relação ao diagrama atualizado. O item antigo de `NivelPrivilegio` foi substituído nesta análise: **esse enum não aparece no diagrama atualizado**, que representa a administração por `PerfilAdministrador` associado a `Usuario`.

| # | Elemento | Estado | Observação |
| --- | --- | --- | --- |
| 1 | `Usuario` e privilégio | Feito conforme o diagrama | `Usuario` existe e se relaciona com `PerfilAdministrador`; `NivelPrivilegio` não é parte do modelo atual. |
| 2 | `PerfilAdministrador` | Feito | Entidade e relação com `Usuario` presentes. |
| 3 | `Vinculo` abstrato | Feito | Entidade abstrata presente. |
| 4 | `VinculoAluno` e `VinculoProfessor` | Feito | Especializações e relações presentes, com as ressalvas de multiplicidade acima. |
| 5 | `Bolsa` | Feito | Entidade, operações e associações presentes. |
| 6 | `Espaco` abstrato | Feito | Entidade abstrata e herança presentes. |
| 7 | `SalaDeAula`, `Auditorio` e `Laboratorio` | Feito | Três subclasses presentes. |
| 8 | `Reserva` e `SituacaoReserva` | Feito | Entidade e enum presentes; conferir assinaturas e multiplicidade descritas acima. |
| 9 | `Bloqueio` e `StatusBloqueio` | Feito | Entidade e enum presentes; conferir multiplicidade com `Reserva`. |
| 10 | `SolicitacaoDesbloqueio` e `SituacaoSolicitacao` | Feito | Entidade, enum e relações presentes. |

### Pontos para alinhar com o time

- Decidir se as multiplicidades do diagrama são restrições de domínio; se forem, alinhar principalmente as associações `Espaco`–`Reserva`, `Bloqueio`–`Reserva` e `VinculoProfessor`–`Laboratorio`.
- Atualizar no diagrama as visibilidades e retornos que devem corresponder às assinaturas Java, ou ajustar o código se o desenho for normativo.
- Desativação/exclusão de espaço fica fora do plano atual: a tarefa constava na lista antiga, mas não está no diagrama atualizado nem na API. Reabrir somente se houver requisito confirmado.
- Para vínculos, manter os fluxos atuais e validá-los; corrigir defeitos encontrados. Não ampliar para CRUD administrativo sem requisito explícito.
- Melhorar os componentes compartilhados do frontend onde há repetição, priorizando formulários, tabelas, diálogos acessíveis e notificações.

Esta comparação foi feita por leitura do diagrama e do código; testes e validação visual não foram executados. A classificação de tarefa não substitui critérios de aceitação que não estejam definidos no diagrama ou na lista.

