# Servify

> Plataforma de portfólio e reputação para prestadores de serviço. Conecta clientes a profissionais por meio de vitrine visual de trabalhos, avaliações e contato direto pelo WhatsApp.

![CI](https://github.com/joaoSouza00/Servify/actions/workflows/ci.yml/badge.svg)
![Status](https://img.shields.io/badge/status-MVP%20conclu%C3%ADdo-0F766E)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
![React](https://img.shields.io/badge/React-19-61DAFB)

**[Abrir o Servify](https://servify-omega.vercel.app)** · [Documentação da API](https://servify-api-fj5d.onrender.com/swagger-ui)

Para testar com login, use `cliente@servify.demo` ou `prestador@servify.demo`, senha `servify123`. A API usa um plano gratuito e dorme quando fica sem acesso: a primeira abertura pode levar mais de um minuto.

---

## O problema

Autônomos e pequenas empresas de serviço dependem de indicação boca a boca ou de redes sociais genéricas para mostrar seu trabalho. Marketplaces existentes são transacionais (pedido → orçamento) e não valorizam o portfólio; apps de portfólio, por sua vez, costumam atender um único nicho.

O **Servify** une as duas coisas: uma vitrine visual estilo rede social, com reputação baseada em avaliações e um caminho direto do "gostei do trabalho" ao "falei com o profissional".

## Telas

<table>
  <tr>
    <td><img src="docs/design/implementado/01-feed.png" width="200" alt="Feed"></td>
    <td><img src="docs/design/implementado/02-perfil-publico.png" width="200" alt="Perfil público do prestador"></td>
    <td><img src="docs/design/implementado/11-detalhe-publicacao.png" width="200" alt="Detalhe da publicação"></td>
    <td><img src="docs/design/implementado/03-busca.png" width="200" alt="Busca"></td>
  </tr>
  <tr>
    <td align="center">Feed</td>
    <td align="center">Perfil do prestador</td>
    <td align="center">Publicação</td>
    <td align="center">Busca</td>
  </tr>
  <tr>
    <td><img src="docs/design/implementado/15-perfil-avaliacoes.png" width="200" alt="Avaliações do prestador"></td>
    <td><img src="docs/design/implementado/16-avaliar-servico.png" width="200" alt="Avaliar serviço"></td>
    <td><img src="docs/design/implementado/12-editar-publicacao.png" width="200" alt="Editar publicação"></td>
    <td><img src="docs/design/implementado/17-minha-conta.png" width="200" alt="Minha conta"></td>
  </tr>
  <tr>
    <td align="center">Avaliações</td>
    <td align="center">Avaliar</td>
    <td align="center">Editar publicação</td>
    <td align="center">Minha conta</td>
  </tr>
</table>

<img src="docs/design/implementado/22-perfil-publico-web.png" alt="Perfil público na web">

Todas as telas implementadas estão em [`docs/design/implementado`](docs/design/implementado). Os protótipos ficam em [`docs/design/telas`](docs/design/telas).

## Funcionalidades

- **Contas** — cadastro e login de Cliente ou Prestador, sessão com JWT e refresh token, troca e redefinição de senha por e-mail, exclusão da conta com anonimização dos dados (LGPD)
- **Perfil profissional** — nome, categoria, cidade, bairro, WhatsApp, bio e foto, com link público próprio (`/p/{slug}`)
- **Portfólio** — publicações com até 5 fotos, descrição, categoria e faixa de preço, criadas e editadas no mesmo formato em que aparecem
- **Feed** — trabalhos recentes, com filtro por categoria e cidade, curtidas, compartilhamento e rolagem contínua
- **Avaliações** — nota de 1 a 5 com comentário, uma por cliente e prestador, média e distribuição no perfil
- **Busca** — por palavra-chave (sem diferenciar acentos), categoria, cidade ou bairro e nota mínima
- **Contato** — botão do WhatsApp com mensagem pronta ou mensagens pela própria plataforma, com contador de não lidas

## Destaques técnicos

- **Autenticação (ADR-002):** access token JWT de 15 minutos e refresh token opaco em cookie `HttpOnly`, com rotação e detecção de reuso; o banco guarda só o hash dos tokens. Limite de 5 tentativas de login a cada 15 minutos.
- **Consistência da reputação:** a média é recalculada a cada avaliação com trava na linha do prestador (`SELECT ... FOR UPDATE`), evitando perder atualizações concorrentes.
- **Busca:** consulta nativa com `unaccent` e índices GIN de trigramas, ordenada por nota e quantidade de avaliações.
- **Imagens (ADR-003):** validação pelo conteúdo do arquivo, envio ao Cloudinary fora da transação e miniaturas geradas pela URL da CDN.
- **Erros padronizados:** respostas no formato Problem Details (RFC 9457), com mensagens em português.
- **Banco versionado:** todas as mudanças de schema por migrations do Flyway.

## Stack

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Security (JWT), Spring Data JPA, Bean Validation, Caffeine |
| Banco de dados | PostgreSQL 16, Flyway |
| Mídia e e-mail | Cloudinary, Brevo |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS 4, React Router, React Hook Form, Zod |
| Qualidade | JUnit 5, Testcontainers, Vitest, oxlint, Prettier, Swagger/OpenAPI |
| DevOps | Docker, Docker Compose, GitHub Actions, Render, Vercel, Neon |

## Estrutura do repositório

```
Servify/
├── backend/          # API REST em Spring Boot
├── frontend/         # Aplicação web em React
├── docs/
│   ├── requisitos.md     # Requisitos, regras de negócio e user stories
│   ├── modelo-dados.md   # Modelo de dados e decisões de modelagem
│   ├── deploy.md         # Como publicar (Vercel, Render, Neon)
│   ├── diagramas/        # DER (dbdiagram.io)
│   ├── adr/              # Registros de decisão de arquitetura
│   └── design/           # Protótipos e prints das telas implementadas
├── scripts/          # Automações do projeto
└── render.yaml       # Blueprint da API no Render
```

## Documentação

- [Requisitos e regras de negócio](docs/requisitos.md)
- [Modelo de dados](docs/modelo-dados.md)
- [Decisões de arquitetura (ADRs)](docs/adr/README.md)
- [Deploy](docs/deploy.md)
- API: [Swagger](https://servify-api-fj5d.onrender.com/swagger-ui) ou `http://localhost:8080/swagger-ui` com a aplicação rodando

## Roadmap

Sprints curtas. Entrega do MVP: **01/01/2027**.

| Sprint | Período | Entrega | Status |
|---|---|---|---|
| 0 | até 07/12/2026 | Documentação, modelagem e setup do ambiente | ✅ Concluída |
| 1 | 08/12 – 14/12 | Autenticação, autorização e perfis (US01–US04) | ✅ Concluída |
| 2 | até 16/12 | Portfólio: publicação, perfil público e feed (US05–US08) | ✅ Concluída |
| 3 | 17/12 – 19/12 | Avaliações e reputação (US09–US11) | ✅ Concluída |
| 4 | 20/12 – 23/12 | Busca, filtros e contato via WhatsApp (US12–US13) | ✅ Concluída |
| 5 | 27/12 – 30/12 | Exclusão de conta, redefinição de senha, mensagens, feed por cidade, curtidas, Swagger e deploy (US14–US18) | ✅ Concluída |
| Reserva | 31/12 – 01/01 | Ajustes finais e repositório público | 🟡 Em andamento |

**Pós-MVP:** comentários nas publicações, stories por cidade, mensagens em tempo real (WebSocket) e notificações, app mobile (React Native/Expo), busca por geolocalização (PostGIS), agendamento, favoritos.

## Como executar

Pré-requisitos: **JDK 21**, **Docker Desktop** e **Node.js 22+**.

```bash
# 1. Variáveis de ambiente
cp .env.example .env          # ajuste a senha do banco e o JWT_SECRET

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

- API: `http://localhost:8080` · Swagger: `http://localhost:8080/swagger-ui` · Health check: `http://localhost:8080/actuator/health`
- Sem `CLOUDINARY_URL`, as imagens ficam na pasta `backend/uploads`.
- Sem `BREVO_API_KEY`, o link de redefinição de senha aparece no log da API.
- Para rodar a API também em contêiner: `docker compose --profile app up -d --build`.

### Dados de demonstração

Com `DEMO_DATA=true` no `.env`, a API cria na primeira vez que sobe 13 prestadores de profissões e cidades diferentes, com publicações, avaliações e algumas conversas. Assim dá para testar o feed, a busca e os filtros sem cadastrar nada.

| Conta | E-mail | Senha |
|---|---|---|
| Cliente | `cliente@servify.demo` | `servify123` |
| Prestador | `prestador@servify.demo` | `servify123` |

Os perfis, as avaliações e os números de WhatsApp são fictícios, e as fotos foram geradas por IA.

## Testes

```bash
# Backend: integração com PostgreSQL real (Testcontainers, precisa do Docker) e unidade
cd backend
./mvnw verify                 # Windows: .\mvnw.cmd verify

# Frontend: regras que rodam na tela (preço, nota, WhatsApp, filtros, imagens)
cd frontend
npm test
```

O CI roda os testes, o lint, o build do frontend e o build da imagem Docker a cada pull request.

## Autor

**João Souza** — Estudante de Engenharia de Software (PUCRS)
[GitHub](https://github.com/joaoSouza00)
