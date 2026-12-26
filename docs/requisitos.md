# Servify — Especificação de Requisitos (MVP)

| Versão | Data | Autor | Descrição |
|---|---|---|---|
| 1.0 | 15/10/2026 | João Souza | Versão inicial (Sprint 0) |

---

## 1. Visão geral

O Servify é uma plataforma web de portfólio e reputação para prestadores de serviço. Profissionais publicam fotos dos trabalhos realizados; clientes descobrem profissionais por categoria e cidade, avaliam o serviço e entram em contato diretamente pelo WhatsApp.

### 1.1 Atores

| Ator | Descrição |
|---|---|
| **Visitante** | Usuário não autenticado. Pode navegar pelo feed, buscar e ver perfis públicos. |
| **Cliente** | Usuário autenticado que contrata serviços. Pode avaliar prestadores. |
| **Prestador** | Usuário autenticado que oferece serviços. Mantém perfil profissional e portfólio. |

### 1.2 Fora do escopo do MVP

Agendamento, pagamentos, chat em tempo real (o MVP tem mensagens com atualização periódica, RF22), favoritos, notificações push ou por e-mail, busca por raio geográfico (PostGIS), app mobile nativo, painel administrativo, verificação de identidade do prestador e resposta do prestador às avaliações.

---

## 2. Requisitos funcionais

### Autenticação e conta
| ID | Requisito | Prioridade |
|---|---|---|
| RF01 | O sistema deve permitir cadastro com nome, e-mail, senha e tipo de conta (Cliente ou Prestador). | Must |
| RF02 | O sistema deve permitir login com e-mail e senha, retornando access token e refresh token. | Must |
| RF03 | O sistema deve permitir renovar o access token a partir de um refresh token válido. | Must |
| RF04 | O sistema deve permitir logout, invalidando o refresh token. | Must |
| RF05 | O sistema deve permitir redefinição de senha por link enviado ao e-mail. | Should |
| RF06 | O usuário deve poder editar seus dados e alterar a senha. | Must |
| RF07 | O usuário deve poder excluir a própria conta. | Should |

### Perfil do prestador
| ID | Requisito | Prioridade |
|---|---|---|
| RF08 | O prestador deve poder completar o perfil profissional: foto, nome profissional, categoria, cidade, bairro, WhatsApp e descrição. | Must |
| RF09 | O sistema deve exibir o perfil público do prestador com dados, portfólio, nota média e total de avaliações. | Must |
| RF10 | O perfil público deve ter URL amigável e compartilhável (`/p/{slug}`). | Should |

### Portfólio
| ID | Requisito | Prioridade |
|---|---|---|
| RF11 | O prestador deve poder criar publicação com imagens, descrição, categoria e faixa de preço. | Must |
| RF12 | O prestador deve poder editar e excluir as próprias publicações. | Must |
| RF13 | O sistema deve exibir um feed paginado de publicações, das mais recentes para as mais antigas. | Must |
| RF14 | O sistema deve exibir o detalhe de uma publicação. | Must |
| RF23 | O feed deve poder ser filtrado por cidade, e a última escolha deve ser lembrada no dispositivo. | Should |
| RF24 | O usuário autenticado deve poder curtir e descurtir publicações, e todos devem ver o total de curtidas. | Should |

### Avaliações
| ID | Requisito | Prioridade |
|---|---|---|
| RF15 | O cliente deve poder avaliar um prestador com nota de 1 a 5 e comentário opcional. | Must |
| RF16 | O cliente deve poder editar ou excluir a própria avaliação. | Should |
| RF17 | O sistema deve listar as avaliações de um prestador, paginadas, das mais recentes para as mais antigas. | Must |
| RF18 | O sistema deve exibir a distribuição das notas (quantidade por estrela). | Could |

### Busca e contato
| ID | Requisito | Prioridade |
|---|---|---|
| RF19 | O sistema deve permitir buscar prestadores por palavra-chave, categoria, cidade e nota mínima. | Must |
| RF20 | O sistema deve listar as categorias de serviço disponíveis. | Must |
| RF21 | O sistema deve oferecer botão de contato que abre o WhatsApp do prestador com mensagem pré-formatada. | Must |
| RF22 | O cliente deve poder enviar mensagens a um prestador pela plataforma, e os dois devem ver suas conversas e quantas mensagens não leram. | Should |

---

## 3. Requisitos não funcionais

| ID | Categoria | Requisito |
|---|---|---|
| RNF01 | Segurança | Senhas armazenadas com hash BCrypt (custo ≥ 10). Nunca trafegar ou registrar senha em log. |
| RNF02 | Segurança | Autenticação stateless via JWT. Access token com validade de 15 min; refresh token de 7 dias, armazenado no banco e revogável. |
| RNF03 | Segurança | Todas as entradas validadas no backend (Bean Validation), independentemente da validação do frontend. |
| RNF04 | Segurança | Limite de 5 tentativas de login por e-mail a cada 15 minutos. |
| RNF05 | Segurança | Segredos (chaves JWT, credenciais de banco e de mídia) apenas em variáveis de ambiente, nunca no repositório. |
| RNF06 | Segurança | CORS restrito aos domínios do frontend. |
| RNF07 | Desempenho | Endpoints de leitura com tempo de resposta p95 < 500 ms com 10 mil publicações no banco. |
| RNF08 | Desempenho | Toda listagem paginada, com no máximo 50 itens por página. |
| RNF09 | Desempenho | Imagens servidas por CDN e redimensionadas (miniatura no feed, tamanho completo no detalhe). |
| RNF10 | Usabilidade | Interface responsiva, de 360 px (celular) a 1440 px (desktop). |
| RNF11 | Usabilidade | Mensagens de erro claras e em português, sem expor detalhes técnicos. |
| RNF12 | Manutenibilidade | Cobertura mínima de 70% de testes nas classes de serviço (regras de negócio). |
| RNF13 | Manutenibilidade | API documentada em OpenAPI/Swagger, disponível em `/swagger-ui`. |
| RNF14 | Manutenibilidade | Evolução do schema do banco exclusivamente por migrations versionadas (Flyway). |
| RNF15 | Portabilidade | Ambiente local completo executável com `docker compose up`. |
| RNF16 | Conformidade | Atender à LGPD: coletar apenas os dados necessários e permitir exclusão da conta (RN22). |
| RNF17 | Observabilidade | Respostas de erro com padrão único (RFC 7807 — Problem Details) e logs estruturados com ID de requisição. |

---

## 4. Regras de negócio

### Conta
| ID | Regra |
|---|---|
| RN01 | O e-mail é único no sistema e comparado sem diferenciar maiúsculas de minúsculas. |
| RN02 | A senha deve ter de 8 a 72 caracteres, com pelo menos uma letra e um número. O máximo de 72 vem do BCrypt, que ignora o que passar disso. |
| RN03 | O tipo de conta (Cliente ou Prestador) é escolhido no cadastro e não pode ser alterado no MVP. |

### Prestador
| ID | Regra |
|---|---|
| RN04 | O WhatsApp deve ser um celular brasileiro válido, armazenado no formato E.164 (ex.: `+5551999999999`). |
| RN05 | O prestador só aparece em buscas e no feed quando o perfil está completo (foto, categoria, cidade e WhatsApp). |
| RN06 | O slug do perfil público é gerado a partir do nome profissional, é único e recebe sufixo numérico em caso de conflito (`carlos-reformas-2`). |

### Publicações
| ID | Regra |
|---|---|
| RN07 | Apenas usuários do tipo Prestador podem criar publicações. |
| RN08 | Cada publicação tem de 1 a 5 imagens, nos formatos JPEG, PNG ou WEBP, com até 5 MB cada. A ordem definida pelo prestador é preservada, e a primeira imagem é a capa. |
| RN09 | A descrição deve ter entre 10 e 1.000 caracteres. |
| RN10 | A faixa de preço é opcional. Quando informada: valores ≥ 0 e preço mínimo ≤ preço máximo. Sem preço, exibe "Sob consulta". |
| RN11 | Apenas o autor pode editar ou excluir uma publicação. |
| RN12 | A exclusão de publicação é lógica (soft delete): ela some das listagens, mas permanece no banco para auditoria. |
| RN27 | O filtro de cidade do feed compara só a cidade do prestador (não o bairro), sem diferenciar maiúsculas nem acentos. O seletor lista apenas cidades com publicações visíveis. |
| RN28 | Cada pessoa curte uma publicação no máximo uma vez (garantido pela chave primária). Visitantes só veem o total. Ao excluir a conta, as curtidas dela são removidas. |

### Avaliações
| ID | Regra |
|---|---|
| RN13 | Apenas usuários do tipo Cliente podem avaliar. |
| RN14 | Cada cliente pode ter no máximo uma avaliação por prestador (garantido também por constraint UNIQUE no banco). Para mudar a nota, edita a existente. |
| RN15 | A nota é um número inteiro de 1 a 5. O comentário é opcional, com até 500 caracteres. |
| RN16 | A nota média do prestador é recalculada a cada inclusão, edição ou exclusão de avaliação e armazenada no perfil (desnormalização para desempenho de leitura). |
| RN17 | A média é exibida com uma casa decimal. Prestadores sem avaliações exibem "Novo" no lugar da nota. |
| RN18 | Avaliações só podem ser editadas ou excluídas pelo próprio autor. |

### Busca e contato
| ID | Regra |
|---|---|
| RN19 | A busca por palavra-chave considera nome profissional, descrição do perfil, nome e sinônimos da categoria (ex.: "faxina" encontra Diarista) e descrição das publicações, sem diferenciar maiúsculas nem acentos. O filtro de cidade também procura no bairro. |
| RN20 | Ordenação padrão dos resultados da busca: nota média (desc), depois quantidade de avaliações (desc). |
| RN21 | A mensagem pré-formatada do WhatsApp segue o modelo: "Olá, {nomeProfissional}! Vi seu trabalho no Servify e gostaria de um orçamento." |

### Mensagens
| ID | Regra |
|---|---|
| RN24 | Só o cliente inicia uma conversa, e existe no máximo uma conversa por par cliente-prestador. Uma nova mensagem pelo perfil continua a conversa existente. |
| RN25 | A mensagem tem de 1 a 1.000 caracteres (espaços nas pontas não contam). Só os dois participantes veem e enviam mensagens na conversa. |
| RN26 | Não lidas são as mensagens do outro participante enviadas depois da última vez que a conversa foi aberta. Enviar uma mensagem também marca a conversa como lida. Quem excluiu a conta aparece como "Usuário removido" e não recebe mais mensagens. |

### Privacidade
| ID | Regra |
|---|---|
| RN22 | Ao excluir a conta, os dados pessoais são anonimizados. Publicações do prestador são removidas; avaliações feitas por cliente permanecem com autor "Usuário removido" para preservar a reputação dos prestadores. |

### Categorias
| ID | Regra |
|---|---|
| RN23 | As categorias (profissões) são uma lista fixa de cerca de 100 profissões comuns no Brasil, carregada por migration, cada uma com sinônimos. A escolha é feita num campo com busca enquanto se digita. Não há cadastro de profissão pela interface no MVP: quem não encontrar a sua escolhe "Outros" e descreve o serviço na bio. Uma lista fechada evita duplicadas e erros de digitação que quebrariam a busca e os filtros. |

---

## 5. User stories

Estimativa em story points (Fibonacci). Critérios de aceite no formato Dado / Quando / Então.

### Sprint 1 — Autenticação e perfis

**US01 — Cadastro** · RF01 · 5 pts
> Como visitante, quero criar uma conta escolhendo se sou cliente ou prestador, para usar a plataforma.

- Dado dados válidos, quando envio o cadastro, então a conta é criada e recebo os tokens de acesso.
- Dado um e-mail já cadastrado (inclusive com maiúsculas diferentes), quando envio, então recebo erro 409 "E-mail já cadastrado". (RN01)
- Dada uma senha fora da regra, quando envio, então recebo erro 400 indicando o requisito. (RN02)

**US02 — Login e sessão** · RF02, RF03, RF04 · 5 pts
> Como usuário, quero entrar com e-mail e senha e continuar logado, para não precisar me autenticar a todo momento.

- Dadas credenciais válidas, quando faço login, então recebo access e refresh token.
- Dadas credenciais inválidas, então recebo erro 401 genérico ("E-mail ou senha inválidos"), sem indicar qual campo errou.
- Dado um access token expirado e um refresh token válido, quando renovo, então recebo um novo access token.
- Dado que fiz logout, quando uso o refresh token antigo, então recebo 401.
- Dadas 5 tentativas erradas em 15 minutos, então a sexta é bloqueada com 429. (RNF04)

**US03 — Perfil profissional** · RF08 · 5 pts
> Como prestador, quero completar meu perfil profissional, para aparecer nas buscas.

- Dado um prestador sem perfil completo, então ele não aparece na busca nem no feed. (RN05)
- Dado um WhatsApp inválido, quando salvo, então recebo erro de validação. (RN04)
- Dado que salvo o perfil, então um slug único é gerado. (RN06)
- Dado um usuário do tipo Cliente, quando tenta acessar este recurso, então recebe 403.

**US04 — Minha conta** · RF06 · 3 pts
> Como usuário, quero editar meus dados e alterar a senha.

- Para alterar a senha, a senha atual deve ser informada e validada.

### Sprint 2 — Portfólio

**US05 — Criar publicação** · RF11 · 8 pts
> Como prestador, quero publicar fotos de um serviço realizado, para mostrar a qualidade do meu trabalho.

- Dado que envio de 1 a 5 imagens válidas e descrição válida, então a publicação é criada e aparece no meu perfil, com as imagens na ordem que defini. (RN08, RN09)
- Dado que envio mais de 5 imagens, então recebo erro 400. (RN08)
- A tela de publicar e de editar mostra a publicação como ela vai aparecer; posso trocar, remover e escolher a foto de capa ali mesmo.
- Dada uma imagem acima de 5 MB ou em formato inválido, então recebo erro 400. (RN08)
- Dado preço mínimo maior que o máximo, então recebo erro 400. (RN10)
- Dado um usuário do tipo Cliente, quando tenta publicar, então recebe 403. (RN07)

**US06 — Editar e excluir publicação** · RF12 · 3 pts
> Como prestador, quero editar ou excluir minhas publicações.

- Dado que não sou o autor, quando tento editar ou excluir, então recebo 403. (RN11)
- Dado que excluo, então a publicação some do feed e do perfil, mas permanece no banco. (RN12)

**US07 — Feed** · RF13, RF14 · 5 pts
> Como visitante, quero rolar um feed de trabalhos recentes, para descobrir profissionais.

- O feed exibe apenas publicações de prestadores com perfil completo, das mais recentes para as mais antigas. (RN05)
- A paginação retorna no máximo 50 itens por página. (RNF08)
- Ao abrir uma publicação, vejo imagens, descrição, preço ("Sob consulta" se vazio) e link para o perfil. (RN10)

**US08 — Perfil público** · RF09, RF10 · 3 pts
> Como visitante, quero ver o perfil de um prestador com seu portfólio, para avaliar se quero contratá-lo.

- O perfil é acessível pela URL `/p/{slug}` sem login.
- Prestadores sem avaliações exibem "Novo" no lugar da nota. (RN17)

### Sprint 3 — Avaliações

**US09 — Avaliar prestador** · RF15 · 5 pts
> Como cliente, quero avaliar um prestador, para ajudar outras pessoas a decidir.

- Dado que já avaliei este prestador, quando tento avaliar de novo, então recebo 409 e sou orientado a editar a avaliação existente. (RN14)
- Dada uma nota fora de 1 a 5 ou um comentário com mais de 500 caracteres, então recebo erro 400. (RN15)
- Dado um usuário do tipo Prestador, quando tenta avaliar, então recebe 403. (RN13)
- Após avaliar, a média e o total do prestador são atualizados. (RN16)

**US10 — Gerenciar minha avaliação** · RF16 · 3 pts
> Como cliente, quero editar ou excluir minha avaliação.

- Apenas o autor pode editar ou excluir. (RN18)
- A média é recalculada após a alteração. (RN16)

**US11 — Ver avaliações** · RF17, RF18 · 3 pts
> Como visitante, quero ler as avaliações de um prestador.

- A lista é paginada, das mais recentes para as mais antigas.
- A distribuição por estrelas é exibida.

### Sprint 4 — Busca e contato

**US12 — Buscar prestadores** · RF19, RF20 · 8 pts
> Como cliente, quero buscar profissionais por palavra-chave, categoria, cidade e nota, para encontrar quem preciso.

- A busca por "eletrica" encontra "Elétrica". (RN19)
- Os filtros são combináveis.
- Os resultados vêm ordenados por nota e, em seguida, por quantidade de avaliações. (RN20)
- Uma busca sem resultados retorna lista vazia (200), não erro.

**US13 — Contato via WhatsApp** · RF21 · 2 pts
> Como cliente, quero falar com o prestador pelo WhatsApp com um clique.

- O botão abre `https://wa.me/{numero}?text={mensagem}` com a mensagem codificada para URL. (RN21)

### Sprint 5 — Qualidade e entrega

**US14 — Excluir conta** · RF07 · 3 pts
> Como usuário, quero excluir minha conta e meus dados.

- Os dados pessoais são anonimizados conforme RN22.

**US15 — Redefinir senha** · RF05 · 5 pts
> Como usuário, quero redefinir a senha se a esqueci.

- O link expira em 30 minutos e só pode ser usado uma vez.
- A resposta é a mesma se o e-mail existe ou não (evita enumeração de usuários).

**US16 — Mensagens** · RF22 · 8 pts
> Como cliente, quero conversar com o prestador pelo Servify, para combinar o serviço sem sair da plataforma.

- No perfil do prestador, "Enviar mensagem" abre a conversa (ou cria na primeira mensagem). (RN24)
- A aba Mensagens lista as conversas da mais recente para a mais antiga, com a última mensagem e o número de não lidas. (RN26)
- Com a conversa aberta, as mensagens novas aparecem em até 5 segundos.
- Quem não participa da conversa recebe 404. (RN25)

**US17 — Feed da minha cidade** · RF23 · 3 pts
> Como visitante, quero ver só os trabalhos da minha cidade, para encontrar quem pode me atender.

- Dado que escolho uma cidade, então o feed mostra apenas prestadores dela, junto com o filtro de profissão. (RN27)
- No card do feed posso compartilhar a publicação sem abri-la.
- Dado que volto ao app, então a última cidade escolhida continua selecionada.

**US18 — Curtir publicação** · RF24 · 3 pts
> Como usuário, quero curtir trabalhos, para mostrar que gostei.

- Dado que curto duas vezes, então conta uma curtida só. (RN28)
- Dado um visitante, quando toca em curtir, então vai para o login e volta para a mesma tela.

---

## 6. Limitações conhecidas e riscos

| Item | Descrição | Mitigação |
|---|---|---|
| Avaliações sem comprovação | Como o contato acontece fora da plataforma (WhatsApp), não é possível provar que o cliente contratou o serviço. | Uma avaliação por cliente por prestador (RN14). Em versão futura, avaliação vinculada a uma conversa ou agendamento. |
| Prestador sem verificação | Não há validação de identidade ou CNPJ. | Planejado para pós-MVP (selo "Perfil verificado"). |
| Custo de mídia | Uploads consomem armazenamento e banda. | Limites da RN08 e compressão pelo Cloudinary. |
| Mensagens sem tempo real | As mensagens são buscadas a cada 5 segundos com a conversa aberta, e não há aviso por e-mail ou push. | Contador de não lidas no menu. Em versão futura, WebSocket e notificações. |
| Prazo | Desenvolvimento individual com prazo até janeiro. | Priorização MoSCoW: itens *Should* e *Could* podem ir para a v2 sem comprometer o MVP. |

