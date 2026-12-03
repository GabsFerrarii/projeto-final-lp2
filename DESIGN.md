---
name: Sistema de Reserva de Espaços Universitários
description: Grade tipográfica para encontrar e gerir espaços acadêmicos.
colors:
  primary: "#D2FF38"
  neutral-bg: "#F4F1E9"
  neutral-surface: "#FFFDF8"
  neutral-ink: "#171914"
  neutral-secondary-text: "#4F534B"
  neutral-field-line: "#777970"
  structural-line: "#20221D"
  success: "#27764B"
  warning: "#9B6000"
  danger: "#B52B25"
  focus: "#4457D8"
typography:
  display:
    fontFamily: "Bricolage Grotesque, Arial, sans-serif"
    fontSize: "clamp(2.8rem, 5.1vw, 5rem)"
    fontWeight: 710
    lineHeight: 0.94
    letterSpacing: "-0.075em"
  body:
    fontFamily: "Bricolage Grotesque, Arial, sans-serif"
    fontSize: "1rem"
    fontWeight: 400
    lineHeight: 1.5
rounded:
  square: "0px"
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.neutral-ink}"
    rounded: "{rounded.square}"
    height: "44px"
    padding: "0 16px"
  button-secondary:
    backgroundColor: "{colors.neutral-surface}"
    textColor: "{colors.neutral-ink}"
    rounded: "{rounded.square}"
    height: "44px"
    padding: "0 16px"
  input:
    backgroundColor: "{colors.neutral-surface}"
    textColor: "{colors.neutral-ink}"
    rounded: "{rounded.square}"
    height: "45px"
    padding: "10px 12px"
  navigation:
    backgroundColor: "{colors.neutral-bg}"
    textColor: "{colors.neutral-ink}"
    height: "70px"
    padding: "0 12px"
  capacity-cell:
    backgroundColor: "{colors.neutral-surface}"
    textColor: "{colors.neutral-ink}"
    rounded: "{rounded.square}"
    height: "142px"
    padding: "13px 15px"
---

# Design System: Sistema de Reserva de Espaços Universitários

## Overview

**Creative North Star: “A Grade que Orienta”**

A estrutura tipográfica modular organiza o catálogo e as tarefas administrativas. A interface combina áreas de papel claro, texto escuro, linhas de construção e títulos de formas marcantes. O verde cítrico aparece em ações e seleções e, no acesso, ocupa uma área própria como elemento de identidade.

A grade entra onde ajuda a reconhecer escala e agrupamento: nos painéis numéricos do catálogo, no acesso e na navegação selecionada. Rotas, filtros, formulários e tabelas continuam a usar controles web familiares. A capacidade e a disponibilidade vêm dos dados do produto.

**Key Characteristics:**

- Células alinhadas com separadores nítidos.
- Bricolage Grotesque auto-hospedada para títulos, conteúdo e dados.
- Um acento cítrico que marca ações ou seleção.
- Hierarquia repetida entre catálogo, gestão e formulários.

## Colors

A paleta clara reserva a cor mais intensa para destacar decisões e elementos importantes.

### Primary

- **Verde cítrico** (`{colors.primary}`): preenche o botão principal, a opção ativa e algumas áreas de identidade.

### Neutral

- **Papel** (`{colors.neutral-bg}`): fundo principal do portal.
- **Papel branco** (`{colors.neutral-surface}`): fundo de formulários, tabelas e células.
- **Tinta** (`{colors.neutral-ink}`): texto principal, contornos e ícone da marca.
- **Texto secundário** (`{colors.neutral-secondary-text}`): instruções e contexto de menor prioridade.
- **Linha** (`{colors.structural-line}`): divisões e limites entre unidades da grade. Campos usam um contorno mais leve (`{colors.neutral-field-line}`).

### Semantic

- **Sucesso** (`{colors.success}`): conexão disponível e estado positivo.
- **Atenção** (`{colors.warning}`): reserva ou condição que pede atenção.
- **Erro** (`{colors.danger}`): falha que impede uma tarefa ou conexão.
- **Foco** (`{colors.focus}`): contorno de teclado visível.

**The Cor da Informação Rule.** Verde e âmbar representam estados diferentes e acompanham um rótulo textual; a cor isolada não comunica disponibilidade.

## Typography

**Display Font:** Bricolage Grotesque (com Arial e sans-serif como fallback)

**Body Font:** Bricolage Grotesque (com Arial e sans-serif como fallback)

**Character:** Uma família variável de desenho expressivo dá contorno aos títulos e conserva legibilidade nos controles. Os números de capacidade usam algarismos tabulares.

### Hierarchy

- **Display** (peso 710, `clamp(2.8rem, 5.1vw, 5rem)`, linha 0.94): entrada e títulos de destaque.
- **Headline** (peso 680, `clamp(2.1rem, 5.5vw, 4.25rem)`, linha 0.99): título da página.
- **Title** (peso 650, `1.18–1.55rem`, linha 1.05): nomes de espaços e seções.
- **Body** (peso 400, `1rem`, linha 1.5): instruções, mensagens e conteúdo; manter linhas de leitura perto de 65ch.
- **Label** (peso 610–690, `0.63–0.81rem`): campos, estados e colunas. Maiúsculas só em tipos e cabeçalhos de tabelas.

**The Type Carries Scale Rule.** Use números grandes para dimensões fornecidas pelo produto, como capacidade, e mantenha a unidade explícita.

## Layout

O conteúdo principal fica limitado a 1500px. A navegação ocupa uma barra horizontal de 70px em telas amplas; abaixo de 1050px, quebra para uma segunda faixa. Abaixo de 700px, a navegação tem rolagem horizontal e o conteúdo mantém margens laterais de 16px. O catálogo usa três colunas, reduzidas a duas até 1050px e a uma até 700px.

Linhas partilhadas unem itens vizinhos no catálogo e nas tabelas. Os filtros ficam acima do conteúdo que limitam. O ritmo combina grupos compactos com separações de 16–24px entre áreas. A grade de 24px fica restrita ao painel numérico que apresenta capacidade; o acesso usa uma superfície cítrica sem textura.

## Elevation & Depth

O sistema é essencialmente plano. A hierarquia vem do papel, das linhas e das áreas de cor. O diálogo usa uma sombra para se separar do conteúdo que bloqueia; essa exceção não é o estilo padrão de cartões.

## Shapes

Controles, cartões e diálogos usam cantos retos (`0px`). Linhas contínuas definem limites e juntam itens alinhados. O ícone da marca pode conter curvas pequenas dentro de uma forma quadrada; botões e superfícies não viram pílulas.

## Components

### Buttons

Botões nomeiam a ação. O primário usa fundo cítrico, texto escuro, contorno e altura mínima de 44px. O secundário usa papel branco. Hover inverte temporariamente o botão primário; pressão dá retorno curto. Foco usa contorno azul com afastamento.

### Cards / Containers

O catálogo organiza células sem espaço entre cartões e partilha suas linhas. Cada célula apresenta tipo, nome, departamento, capacidade e estado informado pela API. Painéis de formulário e resumo usam um limite fino e fundo branco, sem sombra.

### Inputs / Fields

Campos têm altura mínima de 45px, contorno de 1px, fundo branco e texto de 16px. Foco escurece a linha e adiciona um acento inferior. Campos ficam nomeados e erros mantêm uma cor e mensagem explícitas.

### Navigation

A barra reúne marca, rotas curtas de Espaços, Reservas e Perfil, e conta. A rota ativa tem uma faixa cítrica sob seu rótulo. As ações de criar solicitação e consultar reservas próprias convivem na página Reservas. No celular, a barra reduz o usuário a uma identificação compacta e mantém logout na própria navegação.

### Célula de capacidade

O valor verdadeiro da capacidade é a forma visual do catálogo: números tabulares grandes assentam numa grade visível e conservam a unidade “lugares”. A grade é uma moldura de leitura, não um desenho de planta.

## Do's and Don'ts

### Do:

- **Do** aplicar a Grade Tipográfica ao portal; o usuário escolheu esta direção: “Gostei de grade tipográfica. Aplique.” (2026-12-02).
- **Do** usar dados e estados recebidos da API em títulos, números e rótulos.
- **Do** manter linhas e células alinhadas em listas, formulários e tabelas.
- **Do** manter controles com alvo de toque de pelo menos 44px e respeitar `prefers-reduced-motion`.

### Don't:

- **Don't** transformar a aplicação autenticada num cartaz ou numa experiência de marketing.
- **Don't** representar espaços com plantas ou disponibilidade inventadas.
- **Don't** distribuir motivos de grade sobre todo o fundo; reserve-os aos elementos que organizam informação.
- **Don't** usar métricas decorativas, gradientes, cartões arredondados repetidos ou texto de estado codificado apenas por cor.
