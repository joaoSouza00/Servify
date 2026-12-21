# Servify

> Plataforma de portfólio e reputação para prestadores de serviço. Conecta clientes a profissionais por meio de vitrine visual de trabalhos, avaliações verificadas e contato direto.

![CI](https://github.com/joaoSouza00/Servify/actions/workflows/ci.yml/badge.svg)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-0F766E)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
![React](https://img.shields.io/badge/React-TypeScript-61DAFB)

---

## O problema

Autônomos e pequenas empresas de serviço dependem de indicação boca a boca ou de redes sociais genéricas para mostrar seu trabalho. Marketplaces existentes são transacionais (pedido → orçamento) e não valorizam o portfólio; apps de portfólio, por sua vez, costumam atender um único nicho.

O **Servify** une as duas coisas: uma vitrine visual estilo rede social, com reputação baseada em avaliações reais e um caminho direto do "gostei do trabalho" ao "falei com o profissional".

## Funcionalidades (MVP)

- **Autenticação e perfis** — cadastro e login com JWT, perfis distintos de Cliente e Prestador
- **Portfólio** — publicações com fotos do serviço, descrição, categoria e faixa de preço
- **Avaliações** — notas de 1 a 5 estrelas com comentário, média calculada no perfil
- **Busca e descoberta** — filtros por categoria, palavra-chave e cidade/bairro
- **Contato direto** — botão para WhatsApp com mensagem pré-formatada

## Telas

Protótipos visuais em [`docs/design/telas`](docs/design/telas).

## Stack

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Security (JWT), Spring Data JPA, Bean Validation |
| Banco de dados | PostgreSQL, Flyway (migrations) |
| Mídia | Cloudinary |
| Frontend | React, TypeScript, Vite, Tailwind CSS |
| Qualidade | JUnit 5, Mockito, Testcontainers, Swagger/OpenAPI |
| DevOps | Docker, Docker Compose, GitHub Actions |

## Estrutura do repositório

```
Servify/
├── backend/          # API REST em Spring Boot
├── frontend/         # Aplicação web em React
├── docs/
│   ├── requisitos.md     # Requisitos, regras de negócio e user stories
│   ├── modelo-dados.md   # Modelo de dados e decisões de modelagem
│   ├── diagramas/        # DER (dbdiagram.io)
│   ├── adr/              # Registros de decisão de arquitetura
│   └── design/telas/     # Protótipos de telas
└── scripts/          # Automações do projeto
```

## Documentação

- [Requisitos e regras de negócio](docs/requisitos.md)
- [Modelo de dados](docs/modelo-dados.md)
- [Decisões de arquitetura (ADRs)](docs/adr/README.md)

## Roadmap

Sprints curtas. Entrega do MVP: **01/01/2027**.

| Sprint | Período | Entrega | Status |
|---|---|---|---|
| 0 | até 07/12/2026 | Documentação, modelagem e setup do ambiente | ✅ Concluída |
| 1 | 08/12 – 14/12 | Autenticação, autorização e perfis (US01–US04) | ✅ Concluída |
| 2 | até 16/12 | Portfólio: publicação, perfil público e feed (US05–US08) | 🟡 Em andamento |
| 3 | 17/12 – 19/12 | Avaliações e reputação (US09–US11) | ⚪ |
| 4 | 20/12 – 23/12 | Busca, filtros e contato via WhatsApp (US12–US13) | ⚪ |
| 5 | 27/12 – 30/12 | Exclusão de conta, redefinição de senha, Swagger e deploy (US14–US15) | ⚪ |
| Reserva | 31/12 – 01/01 | Ajustes finais e repositório público | ⚪ |

**Pós-MVP:** app mobile (React Native/Expo), busca por geolocalização (PostGIS), agendamento, favoritos.

## Como executar

Pré-requisitos: **JDK 21**, **Docker Desktop** e **Node.js 22+**.

```bash
# 1. Variáveis de ambiente
cp .env.example .env          # ajuste a senha do banco

# 2. Banco de dados
docker compose up -d

# 3. API (na pasta backend)
cd backend
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run

# 4. Web (em outro terminal, na pasta frontend)
cd frontend
npm install
npm run dev                   # http://localhost:5173
```

A API sobe em `http://localhost:8080`. Health check: `http://localhost:8080/actuator/health`.

## Testes

```bash
# Backend: integração com PostgreSQL real (Testcontainers, precisa do Docker) e unidade
cd backend
./mvnw verify                 # Windows: .\mvnw.cmd verify

# Frontend: regras que rodam na tela (preço, nota, WhatsApp, filtros da busca)
cd frontend
npm test
```

O CI roda os dois a cada pull request.

## Autor

**João Souza** — Estudante de Engenharia de Software (PUCRS)
[GitHub](https://github.com/joaoSouza00)
