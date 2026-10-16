# Servify

> Plataforma de portfólio e reputação para prestadores de serviço. Conecta clientes a profissionais por meio de vitrine visual de trabalhos, avaliações verificadas e contato direto.

![Status](https://img.shields.io/badge/status-em%20desenvolvimento-0F766E)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-6DB33F)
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
| Backend | Java 21, Spring Boot 3, Spring Security (JWT), Spring Data JPA, Bean Validation |
| Banco de dados | PostgreSQL, Flyway (migrations) |
| Mídia | Cloudinary / AWS S3 |
| Frontend | React, TypeScript, Vite, Tailwind CSS |
| Qualidade | JUnit 5, Mockito, Testcontainers, Swagger/OpenAPI |
| DevOps | Docker, Docker Compose, GitHub Actions |

## Estrutura do repositório

## Roadmap

- [ ] **Sprint 0** — Documentação, modelagem de dados e setup do ambiente
- [ ] **Sprint 1** — Autenticação, autorização e perfis
- [ ] **Sprint 2** — Portfólio e upload de imagens
- [ ] **Sprint 3** — Avaliações e reputação
- [ ] **Sprint 4** — Busca, filtros e contato via WhatsApp
- [ ] **Sprint 5** — Testes, deploy e refinamentos

**Pós-MVP:** app mobile (React Native/Expo), busca por geolocalização (PostGIS), agendamento, favoritos.

## Como executar

_Instruções serão adicionadas na Sprint 1._

## Autor

**João Souza** — Estudante de Engenharia de Software (PUCRS)
[GitHub](https://github.com/joaoSouza00)
