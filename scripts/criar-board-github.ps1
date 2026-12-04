# Cria milestones, labels e issues do Servify no GitHub.
# Requisitos: GitHub CLI instalado (winget install GitHub.cli) e autenticado (gh auth login).
# Uso: na pasta do projeto, rode  .\scripts\criar-board-github.ps1
# Rode apenas uma vez: rodar de novo duplica as issues.

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$Repo = 'joaoSouza00/Servify'
$utf8 = New-Object System.Text.UTF8Encoding $false
$tmp = Join-Path $env:TEMP 'servify-issue.md'

function New-Issue($Title, $Milestone, $Labels, $Body) {
  [IO.File]::WriteAllText($tmp, $Body, $utf8)
  $ghArgs = @('issue','create','--repo',$Repo,'--title',$Title,'--milestone',$Milestone,'--body-file',$tmp)
  foreach ($l in $Labels) { $ghArgs += @('--label',$l) }
  gh @ghArgs
}

Write-Host 'Criando labels...'
gh label create 'user-story' --repo $Repo --color '0F766E' --description 'História de usuário do MVP' --force
gh label create 'setup' --repo $Repo --color '6B7280' --description 'Configuração de ambiente e infraestrutura' --force
gh label create 'backend' --repo $Repo --color '1D4ED8' --description 'API Spring Boot' --force
gh label create 'frontend' --repo $Repo --color 'DB2777' --description 'Aplicação React' --force
gh label create 'infra' --repo $Repo --color '7C3AED' --description 'Docker, CI e deploy' --force
gh label create 'must' --repo $Repo --color 'DC2626' --description 'Prioridade MoSCoW: Must' --force
gh label create 'should' --repo $Repo --color 'F59E0B' --description 'Prioridade MoSCoW: Should' --force

Write-Host 'Criando milestones...'
gh api repos/$Repo/milestones -f title='Sprint 0 — Setup' -f description='Documentação, modelagem e setup do ambiente' -f due_on='2026-12-07T23:59:59Z' --silent
gh api repos/$Repo/milestones -f title='Sprint 1 — Autenticação e perfis' -f description='Autenticação, autorização e perfis' -f due_on='2026-12-14T23:59:59Z' --silent
gh api repos/$Repo/milestones -f title='Sprint 2 — Portfólio' -f description='Portfólio e upload de imagens' -f due_on='2026-12-21T23:59:59Z' --silent
gh api repos/$Repo/milestones -f title='Sprint 3 — Avaliações' -f description='Avaliações e reputação' -f due_on='2026-12-28T23:59:59Z' --silent
gh api repos/$Repo/milestones -f title='Sprint 4 — Busca e contato' -f description='Busca, filtros e contato via WhatsApp' -f due_on='2027-01-04T23:59:59Z' --silent
gh api repos/$Repo/milestones -f title='Sprint 5 — Entrega' -f description='Exclusão de conta, redefinição de senha, testes e deploy' -f due_on='2027-01-11T23:59:59Z' --silent

Write-Host 'Criando issues de setup (Sprint 0)...'
New-Issue 'Configurar projeto Spring Boot no backend' 'Sprint 0 — Setup' @('setup','backend') @'
Gerar o projeto pelo Spring Initializr em `backend/`.

- [ ] Java 21, Gradle ou Maven
- [ ] Dependências: Web, Security, Data JPA, Validation, PostgreSQL Driver, Flyway, Lombok, springdoc-openapi
- [ ] Pacote base `com.servify`
- [ ] Aplicação sobe localmente
'@
New-Issue 'Criar ambiente local com Docker Compose' 'Sprint 0 — Setup' @('setup','infra') @'
- [ ] `docker-compose.yml` com PostgreSQL 16
- [ ] `.env.example` com as variáveis necessárias (sem segredos reais)
- [ ] Backend conecta ao banco via variáveis de ambiente (RNF05, RNF15)
'@
New-Issue 'Configurar projeto React no frontend' 'Sprint 0 — Setup' @('setup','frontend') @'
- [ ] Vite + React + TypeScript em `frontend/`
- [ ] Tailwind CSS com as cores do design system (Figma)
- [ ] ESLint e Prettier
- [ ] Aplicação abre no navegador
'@
New-Issue 'Configurar CI no GitHub Actions' 'Sprint 0 — Setup' @('setup','infra') @'
- [ ] Build e testes do backend a cada push e pull request
- [ ] Build e lint do frontend
- [ ] Badge de status no README
'@

Write-Host 'Criando user stories...'
New-Issue 'US01 — Cadastro (5 pts)' 'Sprint 1 — Autenticação e perfis' @('user-story','must') @'
> Como visitante, quero criar uma conta escolhendo se sou cliente ou prestador, para usar a plataforma.

- Dado dados válidos, quando envio o cadastro, então a conta é criada e recebo os tokens de acesso.
- Dado um e-mail já cadastrado (inclusive com maiúsculas diferentes), quando envio, então recebo erro 409 "E-mail já cadastrado". (RN01)
- Dada uma senha fora da regra, quando envio, então recebo erro 400 indicando o requisito. (RN02)

---
**Requisitos:** RF01 · **Estimativa:** 5 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US02 — Login e sessão (5 pts)' 'Sprint 1 — Autenticação e perfis' @('user-story','must') @'
> Como usuário, quero entrar com e-mail e senha e continuar logado, para não precisar me autenticar a todo momento.

- Dadas credenciais válidas, quando faço login, então recebo access e refresh token.
- Dadas credenciais inválidas, então recebo erro 401 genérico ("E-mail ou senha inválidos"), sem indicar qual campo errou.
- Dado um access token expirado e um refresh token válido, quando renovo, então recebo um novo access token.
- Dado que fiz logout, quando uso o refresh token antigo, então recebo 401.
- Dadas 5 tentativas erradas em 15 minutos, então a sexta é bloqueada com 429. (RNF04)

---
**Requisitos:** RF02, RF03, RF04 · **Estimativa:** 5 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US03 — Perfil profissional (5 pts)' 'Sprint 1 — Autenticação e perfis' @('user-story','must') @'
> Como prestador, quero completar meu perfil profissional, para aparecer nas buscas.

- Dado um prestador sem perfil completo, então ele não aparece na busca nem no feed. (RN05)
- Dado um WhatsApp inválido, quando salvo, então recebo erro de validação. (RN04)
- Dado que salvo o perfil, então um slug único é gerado. (RN06)
- Dado um usuário do tipo Cliente, quando tenta acessar este recurso, então recebe 403.

---
**Requisitos:** RF08 · **Estimativa:** 5 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US04 — Minha conta (3 pts)' 'Sprint 1 — Autenticação e perfis' @('user-story','must') @'
> Como usuário, quero editar meus dados e alterar a senha.

- Para alterar a senha, a senha atual deve ser informada e validada.

---
**Requisitos:** RF06 · **Estimativa:** 3 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US05 — Criar publicação (8 pts)' 'Sprint 2 — Portfólio' @('user-story','must') @'
> Como prestador, quero publicar fotos de um serviço realizado, para mostrar a qualidade do meu trabalho.

- Dado que envio de 1 a 5 imagens válidas e descrição válida, então a publicação é criada e aparece no meu perfil, com as imagens na ordem que defini. (RN08, RN09)
- Dado que envio mais de 5 imagens, então recebo erro 400. (RN08)
- Dada uma imagem acima de 5 MB ou em formato inválido, então recebo erro 400. (RN08)
- Dado preço mínimo maior que o máximo, então recebo erro 400. (RN10)
- Dado um usuário do tipo Cliente, quando tenta publicar, então recebe 403. (RN07)

---
**Requisitos:** RF11 · **Estimativa:** 8 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US06 — Editar e excluir publicação (3 pts)' 'Sprint 2 — Portfólio' @('user-story','must') @'
> Como prestador, quero editar ou excluir minhas publicações.

- Dado que não sou o autor, quando tento editar ou excluir, então recebo 403. (RN11)
- Dado que excluo, então a publicação some do feed e do perfil, mas permanece no banco. (RN12)

---
**Requisitos:** RF12 · **Estimativa:** 3 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US07 — Feed (5 pts)' 'Sprint 2 — Portfólio' @('user-story','must') @'
> Como visitante, quero rolar um feed de trabalhos recentes, para descobrir profissionais.

- O feed exibe apenas publicações de prestadores com perfil completo, das mais recentes para as mais antigas. (RN05)
- A paginação retorna no máximo 50 itens por página. (RNF08)
- Ao abrir uma publicação, vejo imagens, descrição, preço ("Sob consulta" se vazio) e link para o perfil. (RN10)

---
**Requisitos:** RF13, RF14 · **Estimativa:** 5 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US08 — Perfil público (3 pts)' 'Sprint 2 — Portfólio' @('user-story','must') @'
> Como visitante, quero ver o perfil de um prestador com seu portfólio, para avaliar se quero contratá-lo.

- O perfil é acessível pela URL `/p/{slug}` sem login.
- Prestadores sem avaliações exibem "Novo" no lugar da nota. (RN17)

---
**Requisitos:** RF09, RF10 · **Estimativa:** 3 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US09 — Avaliar prestador (5 pts)' 'Sprint 3 — Avaliações' @('user-story','must') @'
> Como cliente, quero avaliar um prestador, para ajudar outras pessoas a decidir.

- Dado que já avaliei este prestador, quando tento avaliar de novo, então recebo 409 e sou orientado a editar a avaliação existente. (RN14)
- Dada uma nota fora de 1 a 5 ou um comentário com mais de 500 caracteres, então recebo erro 400. (RN15)
- Dado um usuário do tipo Prestador, quando tenta avaliar, então recebe 403. (RN13)
- Após avaliar, a média e o total do prestador são atualizados. (RN16)

---
**Requisitos:** RF15 · **Estimativa:** 5 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US10 — Gerenciar minha avaliação (3 pts)' 'Sprint 3 — Avaliações' @('user-story','should') @'
> Como cliente, quero editar ou excluir minha avaliação.

- Apenas o autor pode editar ou excluir. (RN18)
- A média é recalculada após a alteração. (RN16)

---
**Requisitos:** RF16 · **Estimativa:** 3 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US11 — Ver avaliações (3 pts)' 'Sprint 3 — Avaliações' @('user-story','must') @'
> Como visitante, quero ler as avaliações de um prestador.

- A lista é paginada, das mais recentes para as mais antigas.
- A distribuição por estrelas é exibida.

---
**Requisitos:** RF17, RF18 · **Estimativa:** 3 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US12 — Buscar prestadores (8 pts)' 'Sprint 4 — Busca e contato' @('user-story','must') @'
> Como cliente, quero buscar profissionais por palavra-chave, categoria, cidade e nota, para encontrar quem preciso.

- A busca por "eletrica" encontra "Elétrica". (RN19)
- Os filtros são combináveis.
- Os resultados vêm ordenados por nota e, em seguida, por quantidade de avaliações. (RN20)
- Uma busca sem resultados retorna lista vazia (200), não erro.

---
**Requisitos:** RF19, RF20 · **Estimativa:** 8 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US13 — Contato via WhatsApp (2 pts)' 'Sprint 4 — Busca e contato' @('user-story','must') @'
> Como cliente, quero falar com o prestador pelo WhatsApp com um clique.

- O botão abre `https://wa.me/{numero}?text={mensagem}` com a mensagem codificada para URL. (RN21)

---
**Requisitos:** RF21 · **Estimativa:** 2 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US14 — Excluir conta (3 pts)' 'Sprint 5 — Entrega' @('user-story','should') @'
> Como usuário, quero excluir minha conta e meus dados.

- Os dados pessoais são anonimizados conforme RN22.

---
**Requisitos:** RF07 · **Estimativa:** 3 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@
New-Issue 'US15 — Redefinir senha (5 pts)' 'Sprint 5 — Entrega' @('user-story','should') @'
> Como usuário, quero redefinir a senha se a esqueci.

- O link expira em 30 minutos e só pode ser usado uma vez.
- A resposta é a mesma se o e-mail existe ou não (evita enumeração de usuários).

---
**Requisitos:** RF05 · **Estimativa:** 5 pts · Detalhes em [docs/requisitos.md](https://github.com/joaoSouza00/Servify/blob/main/docs/requisitos.md)
'@

Write-Host ''
Write-Host 'Pronto! Veja em https://github.com/joaoSouza00/Servify/issues e /milestones'
