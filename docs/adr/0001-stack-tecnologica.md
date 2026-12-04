# ADR-001 — Stack tecnológica do MVP

- **Status:** Aceita
- **Data:** 03/12/2026
- **Autor:** João Souza

## Contexto

O Servify é um projeto individual de portfólio, com MVP previsto para janeiro de 2027. A stack precisa:

- ser usada no mercado brasileiro de vagas de backend e full-stack;
- permitir aplicar boas práticas de arquitetura (camadas, SOLID, testes, documentação de API);
- ser produtiva para uma pessoa só, dentro do prazo;
- atender aos requisitos não funcionais de segurança, desempenho e portabilidade (RNF01–RNF17).

## Decisão

| Camada | Escolha |
|---|---|
| Backend | Java 21 + Spring Boot 4.2 (Web, Security, Data JPA, Validation) |
| Banco de dados | PostgreSQL 16, schema versionado com Flyway |
| Frontend | React + TypeScript + Vite + Tailwind CSS (web responsivo) |
| Testes | JUnit 5, Mockito e Testcontainers (backend); Vitest e React Testing Library (frontend) |
| Documentação da API | springdoc-openapi (Swagger UI) |
| Ambiente local | Docker Compose |
| Repositório | Monorepo: `backend/`, `frontend/`, `docs/` |

## Alternativas consideradas

- **Spring Boot 3.5:** mais material de estudo disponível, mas o suporte open source terminou em 30/06/2026. Começar um projeto novo numa versão sem correções de segurança contradiz os requisitos de segurança do projeto.
- **NestJS + Prisma (TypeScript ponta a ponta):** já conhecida por mim (Studify), mais rápida de começar. Descartada porque o objetivo de portfólio é mostrar domínio de Java/Spring, que concentra mais vagas corporativas.
- **App mobile com React Native/Expo no MVP:** dobraria o trabalho de frontend. Fica para depois do MVP, consumindo a mesma API.
- **Next.js:** renderização no servidor ajudaria no SEO da página pública, mas adiciona uma camada de complexidade desnecessária para o MVP. Pode ser reavaliado se a página pública precisar ser indexada.
- **Repositórios separados para backend e frontend:** descartado; o monorepo facilita a avaliação do projeto e mantém documentação, API e interface versionadas juntas.

## Consequências

- **Positivas:** stack madura, com documentação ampla; Spring Security e Bean Validation cobrem boa parte dos requisitos de segurança; Flyway garante evolução rastreável do banco (RNF14); Testcontainers permite testar contra PostgreSQL real.
- **Negativas:** o Spring tem curva de aprendizado e mais configuração inicial que o NestJS; duas linguagens no repositório (Java e TypeScript).
- **Riscos:** prazo apertado. Mitigação: o frontend começa pelas telas essenciais do MVP, já desenhadas no Figma.
