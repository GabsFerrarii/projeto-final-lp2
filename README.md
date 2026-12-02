# Reserva de Espaços Universitários

Aplicação web para consultar espaços universitários e gerenciar reservas. O projeto é desenvolvido para a disciplina Linguagens de Programação II, da UFRN.

**Docente:** Jerffeson Gomes Dutra

**Integrantes:** Gabriel Ferreira, Jordson Albino, Joamerson Islan e Sérgio Dantas.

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
└── docs/
    ├── DIAGRAMA-DE-CLASSES.mmd
    └── VISAO-DO-PROJETO.md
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
