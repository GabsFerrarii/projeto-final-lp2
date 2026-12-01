# Visão do projeto

## 1. Identificação

**Sistema:** Sistema de Reserva de Espaços Universitários  
**Instituição:** Universidade Federal do Rio Grande do Norte (UFRN)  
**Disciplina:** Linguagens de Programação II  
**Docente:** Jerffeson Gomes Dutra  
**Integrantes:** Gabriel Ferreira, Jordson Albino, Joamerson Islan e Sérgio Victor dos Santos.

## 2. Introdução

O uso de salas, auditórios e laboratórios universitários envolve diferentes pessoas, horários e finalidades. Uma solução centralizada pode facilitar a organização desses ambientes e oferecer maior clareza sobre sua utilização. Este projeto acadêmico propõe uma aplicação web para apoiar esse processo e exercitar conceitos de Programação Orientada a Objetos.

## 3. Problema

A consulta de disponibilidade pode exigir contato com diferentes responsáveis e registros dispersos. Esse cenário favorece conflitos de horários, dificulta a centralização de solicitações e autorizações e reduz a visibilidade sobre o uso dos espaços ao longo do tempo.

## 4. Objetivo geral

Desenvolver um sistema web para o gerenciamento e a reserva de espaços universitários.

## 5. Objetivos específicos

- Centralizar o cadastro dos espaços.
- Permitir consultas de disponibilidade.
- Gerenciar solicitações de reserva.
- Aplicar regras adequadas aos diferentes ambientes, conforme a modelagem aprovada.
- Controlar permissões e vínculos acadêmicos.
- Registrar e acompanhar o histórico de reservas.

## 6. Público-alvo

Alunos, professores e administradores responsáveis pelos espaços universitários.

## 7. Escopo previsto

O escopo em discussão abrange salas de aula, auditórios, laboratórios, usuários e vínculos acadêmicos, solicitações, aprovações e cancelamentos de reservas, controle de disponibilidade e histórico de reservas. O detalhamento dependerá do diagrama de classes e das decisões do grupo.

## 8. Funcionalidades previstas

Estão previstas autenticação, gerenciamento de usuários e espaços, solicitação de reservas, aprovação ou rejeição de solicitações, consulta de disponibilidade, cancelamento, controle de permissões e consulta do histórico. Esta lista expressa o planejamento inicial; essas funcionalidades ainda não foram implementadas.

## 9. Possíveis funcionalidades complementares

Confirmação de presença (check-in), registro de não comparecimento e penalidades temporárias por ausência recorrente são propostas em estudo. Sua inclusão e suas regras dependem de aprovação do grupo e da modelagem final.

## 10. Tecnologias

O back-end usa Java 21, Spring Boot, Spring Data JPA, H2 Database em arquivo e uma API REST; o front-end usa React e TypeScript. O H2 fornece persistência local sem servidor externo. O mapeamento das entidades JPA será definido após a aprovação do diagrama UML.

## 11. Organização do desenvolvimento

O trabalho será colaborativo com Git. Dois integrantes atuarão no back-end e dois no front-end, com integração progressiva entre as partes.

## 12. Restrições e decisões pendentes

O diagrama de classes está em elaboração. A tecnologia de persistência foi definida como H2 Database com Spring Data JPA; as entidades e seus relacionamentos ainda não foram modelados. As políticas específicas de reserva e as regras de penalidade ainda serão definidas ou aprovadas. A configuração do banco não representa a implementação das funcionalidades do sistema.

