# Reserva de Espaços Universitários — LP2

Sistema web para gerenciamento e reserva de espaços universitários, como salas de aula, auditórios e laboratórios. Projeto da disciplina Linguagens de Programação II da UFRN.

**Docente:** Jerffeson Gomes Dutra

**Integrantes:**

- Gabriel Ferreira
- Jordson Albino
- Joamerson Islan
- Sérgio Victor dos Santos

## Tecnologias

**Backend:** Java 21, Spring Boot, Spring Data JPA, H2 em arquivo e Maven Wrapper.  
**Frontend:** React, TypeScript e Vite.

## Estrutura

```text
reserva-espacos-lp2/
├── backend/       # API REST e banco H2 local
├── frontend/      # Interface web
├── docs/          # Documentação do projeto
└── README.md
```

## Como rodar

### Backend

Requer JDK 21. Execute a partir de `backend/`, para que o caminho relativo do banco aponte para o lugar correto:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No Windows/PowerShell, execute:

```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

### Frontend

Requer Node.js e npm. Em outro terminal:

```bash
cd frontend
npm ci
npm run dev
```