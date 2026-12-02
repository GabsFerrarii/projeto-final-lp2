# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Alunos, professores e administradores da UFRN que precisam encontrar espaços e solicitar ou avaliar reservas durante a rotina acadêmica.

## Product Purpose

Centralizar a consulta e a reserva de salas, auditórios e laboratórios, deixando disponibilidade, solicitações, vínculos e bloqueios compreensíveis em um único fluxo.

## Positioning

O produto conecta a elegibilidade acadêmica ao espaço reservado: o usuário vê e solicita recursos compatíveis com seus vínculos, enquanto a administração acompanha a ocupação e as exceções.

## Operating Context

Uso recorrente em computadores e celulares, muitas vezes durante deslocamentos pelo campus. A interface precisa funcionar bem quando a pessoa está procurando um espaço rapidamente e quando um administrador precisa revisar várias solicitações.

## Capabilities and Constraints

A aplicação possui frontend React/TypeScript, API Spring Boot e sessão autenticada com proteção CSRF. O frontend deve manter os fluxos existentes de autenticação, consulta de espaços, reservas, vínculos, bolsas e bloqueios. Exclusão ou desativação de espaços não faz parte do escopo confirmado.

## Brand Commitments

O nome do produto é Sistema de Reserva de Espaços Universitários. A linguagem deve ser direta, acolhedora e acadêmica, sem parecer um painel corporativo genérico.

## Evidence on Hand

O repositório contém telas de login, catálogo de espaços, detalhes, nova reserva, reservas próprias, perfil e administração. Não há imagens de marca ou fotografias fornecidas; a direção visual deve funcionar sem depender de imagens externas.

## Product Principles

- Mostrar disponibilidade e próximo passo com clareza.
- Tratar vínculo acadêmico como contexto útil, não como burocracia.
- Dar peso visual à agenda e ao estado da reserva.
- Manter ações administrativas rápidas e reversíveis.
- Ser confortável no celular e no desktop.

## Accessibility & Inclusion

Usar HTML semântico, foco visível, alvos de toque amplos, contraste suficiente, suporte a teclado e redução de movimento. Mensagens de erro e sucesso devem ser anunciadas por tecnologia assistiva.
