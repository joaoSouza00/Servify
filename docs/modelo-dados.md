# Servify — Modelo de Dados (MVP)

| Versão | Data | Autor | Descrição |
|---|---|---|---|
| 1.0 | 15/10/2026 | João Souza | Modelo inicial baseado em [requisitos.md](requisitos.md) v1.0 |

Banco: **PostgreSQL 16**. Evolução do schema exclusivamente por migrations Flyway (RNF14).

---

## 1. Diagrama entidade-relacionamento

![DER](diagramas/der.png)

> Fonte editável: [`diagramas/servify.dbml`](diagramas/servify.dbml). Para atualizar, cole o arquivo em [dbdiagram.io](https://dbdiagram.io/d) e exporte de novo o PNG.

---

## 2. Decisões de modelagem

| Decisão | Motivo |
|---|---|
| **Chaves UUID** em vez de sequenciais | IDs aparecem em URLs públicas. Sequenciais permitem enumerar recursos (`/posts/1`, `/posts/2`…) e revelam o volume do negócio. |
| **`users` + `provider_profiles` (1:1)** em vez de uma tabela única | Clientes não têm dados profissionais. Separar evita dezenas de colunas nulas e deixa a regra "só prestador tem perfil" explícita no modelo. A PK de `provider_profiles` é a própria FK (`user_id`), o que garante no banco o 1:1. |
| **`role` como `varchar` + `CHECK`** em vez de enum nativo do Postgres | Adicionar valores a enum nativo exige migration especial; `varchar` com `CHECK` é mais simples de evoluir e mapeia direto para `@Enumerated(EnumType.STRING)` no JPA. |
| **Média de avaliações desnormalizada** (`rating_avg`, `rating_count`) | A nota aparece em todo card do feed e da busca. Calcular `AVG()` a cada leitura não escala; leitura é muito mais frequente que escrita (RN16). |
| **Soft delete** em `posts` (`deleted_at`) | Atende RN12 (auditoria). Índices parciais `WHERE deleted_at IS NULL` mantêm as consultas rápidas. |
| **Anonimização** em `users` (`deleted_at`) em vez de `DELETE` | RN22: as avaliações do cliente precisam continuar existindo. A FK continua válida; nome e e-mail são sobrescritos. |
| **Tokens armazenados como hash** (SHA-256) | Se o banco vazar, os tokens não podem ser reutilizados. O mesmo princípio de não guardar senha em texto puro. |
| **`position` em `post_images` com `CHECK (0..4)` + `UNIQUE (post_id, position)`** | O próprio banco impede mais de 5 imagens por publicação (RN08), mesmo que haja bug na aplicação. |
| **`completed` como coluna** | Evita repetir a regra RN05 em toda query de busca e feed. O serviço atualiza a flag ao salvar o perfil. |
| **`timestamptz`** em todas as datas | Armazena em UTC e converte no fuso do cliente. Evita bugs de horário de verão e fuso. |
| **Tentativas de login (RNF04) fora do banco** | Controle em memória (janela deslizante com Caffeine, ver ADR-002). Contador de tentativas não precisa sobreviver a reinício, e evita escrita no banco a cada login. |

---

## 3. Dicionário de dados

### 3.1 `users`
| Coluna | Tipo | Restrições |
|---|---|---|
| id | `uuid` | PK |
| name | `varchar(100)` | NOT NULL |
| email | `varchar(254)` | NOT NULL, UNIQUE, `CHECK (email = lower(email))`. Normalizado para minúsculo na aplicação; o banco garante (RN01) |
| password_hash | `varchar(100)` | NOT NULL. BCrypt gera 60 caracteres; a folga permite trocar o algoritmo no futuro |
| role | `varchar(10)` | NOT NULL, `CHECK (role IN ('CLIENT','PROVIDER'))` |
| created_at | `timestamptz` | NOT NULL, DEFAULT `now()` |
| updated_at | `timestamptz` | NOT NULL, DEFAULT `now()` |
| deleted_at | `timestamptz` | NULL |

### 3.2 `provider_profiles`
| Coluna | Tipo | Restrições |
|---|---|---|
| user_id | `uuid` | PK, FK → `users(id)` |
| slug | `varchar(120)` | NOT NULL, UNIQUE (RN06) |
| professional_name | `varchar(100)` | NOT NULL |
| category_id | `smallint` | FK → `categories(id)`, NULL até completar |
| city | `varchar(100)` | NULL até completar |
| neighborhood | `varchar(100)` | NULL |
| whatsapp | `varchar(14)` | NULL até completar, `CHECK (whatsapp ~ '^\+55[1-9]{2}9[0-9]{8}$')` (RN04) |
| bio | `varchar(500)` | NULL |
| avatar_url | `varchar(500)` | NULL |
| avatar_public_id | `varchar(200)` | NULL |
| rating_avg | `numeric(2,1)` | NOT NULL, DEFAULT 0, `CHECK (rating_avg BETWEEN 0 AND 5)` |
| rating_count | `integer` | NOT NULL, DEFAULT 0, `CHECK (rating_count >= 0)` |
| completed | `boolean` | NOT NULL, DEFAULT false |
| created_at / updated_at | `timestamptz` | NOT NULL |

### 3.3 `categories`
| Coluna | Tipo | Restrições |
|---|---|---|
| id | `smallint` | PK |
| name | `varchar(60)` | NOT NULL, UNIQUE |
| slug | `varchar(60)` | NOT NULL, UNIQUE |
| keywords | `varchar(300)` | NOT NULL, DEFAULT '' — sinônimos separados por vírgula (RN19) |
| featured | `boolean` | NOT NULL, DEFAULT false — atalho no feed |

Carga por migration (RN23): a V4 criou as 18 primeiras (Eletricista, Encanador, Pintor, Pedreiro, Diarista, Outros...) e a V9 ampliou para 107 profissões, com sinônimos (ex.: Diarista: "faxina, faxineira, limpeza") e 12 marcadas como destaque.

### 3.4 `posts`
| Coluna | Tipo | Restrições |
|---|---|---|
| id | `uuid` | PK |
| provider_id | `uuid` | NOT NULL, FK → `provider_profiles(user_id)` |
| category_id | `smallint` | NOT NULL, FK → `categories(id)` |
| description | `varchar(1000)` | NOT NULL, `CHECK (char_length(description) >= 10)` (RN09) |
| price_min | `numeric(10,2)` | NULL, `CHECK (price_min >= 0)` |
| price_max | `numeric(10,2)` | NULL, `CHECK (price_max >= 0)` |
| created_at / updated_at | `timestamptz` | NOT NULL |
| deleted_at | `timestamptz` | NULL |

Restrição de tabela: `CHECK (price_min IS NULL OR price_max IS NULL OR price_min <= price_max)` (RN10).

### 3.5 `post_images`
| Coluna | Tipo | Restrições |
|---|---|---|
| id | `uuid` | PK |
| post_id | `uuid` | NOT NULL, FK → `posts(id)` ON DELETE CASCADE |
| position | `smallint` | NOT NULL, `CHECK (position BETWEEN 0 AND 4)` |
| url | `varchar(500)` | NOT NULL |
| public_id | `varchar(200)` | NOT NULL |

Restrição de tabela: `UNIQUE (post_id, position)`.

### 3.6 `reviews`
| Coluna | Tipo | Restrições |
|---|---|---|
| id | `uuid` | PK |
| provider_id | `uuid` | NOT NULL, FK → `provider_profiles(user_id)` |
| client_id | `uuid` | NOT NULL, FK → `users(id)` |
| rating | `smallint` | NOT NULL, `CHECK (rating BETWEEN 1 AND 5)` (RN15) |
| comment | `varchar(500)` | NULL |
| created_at / updated_at | `timestamptz` | NOT NULL |

Restrições de tabela: `UNIQUE (client_id, provider_id)` (RN14) e `CHECK (client_id <> provider_id)`.

> O tipo de usuário (só CLIENT avalia — RN13) é validado na camada de serviço: uma `CHECK` não consegue consultar outra tabela.

### 3.7 `refresh_tokens` e `password_reset_tokens`
| Coluna | Tipo | Restrições |
|---|---|---|
| id | `uuid` | PK |
| user_id | `uuid` | NOT NULL, FK → `users(id)` ON DELETE CASCADE |
| token_hash | `char(64)` | NOT NULL, UNIQUE |
| expires_at | `timestamptz` | NOT NULL |
| revoked_at / used_at | `timestamptz` | NULL |
| created_at | `timestamptz` | NOT NULL |

### 3.8 `conversations` e `messages` (US16)
| Coluna | Tipo | Restrições |
|---|---|---|
| conversations.id | `uuid` | PK |
| client_id / provider_id | `uuid` | NOT NULL, FK → `users(id)`, UNIQUE juntos (RN24) |
| last_message_at, last_message_preview, last_sender_id | `timestamptz`, `varchar(200)`, `uuid` | NOT NULL — cópia da última mensagem, para a lista não consultar `messages` |
| client_last_read_at / provider_last_read_at | `timestamptz` | NULL — base do contador de não lidas (RN26) |
| messages.id | `uuid` | PK |
| conversation_id | `uuid` | NOT NULL, FK → `conversations(id)` |
| sender_id | `uuid` | NOT NULL, FK → `users(id)` |
| body | `varchar(1000)` | NOT NULL (RN25) |
| created_at | `timestamptz` | NOT NULL |

### 3.9 `post_likes` (US18)
| Coluna | Tipo | Restrições |
|---|---|---|
| post_id | `uuid` | PK, FK → `posts(id)` ON DELETE CASCADE |
| user_id | `uuid` | PK, FK → `users(id)` |
| created_at | `timestamptz` | NOT NULL, DEFAULT `now()` |

A chave primária composta garante uma curtida por pessoa (RN28) e já serve de índice para contar por publicação.

---

## 4. Índices

| Índice | Atende |
|---|---|
| `posts (created_at DESC) WHERE deleted_at IS NULL` | Feed (RF13) |
| `posts (provider_id, created_at DESC) WHERE deleted_at IS NULL` | Portfólio no perfil (RF09) |
| `reviews (provider_id, created_at DESC)` | Lista de avaliações (RF17) |
| `provider_profiles (category_id, city) WHERE completed` | Filtros de busca (RF19, RN05) |
| `provider_profiles (rating_avg DESC, rating_count DESC) WHERE completed` | Ordenação da busca (RN20) |
| GIN `pg_trgm` em `f_unaccent(lower(professional_name))`, `f_unaccent(lower(coalesce(bio, '')))` e `f_unaccent(lower(posts.description)) WHERE deleted_at IS NULL` (V8) | Busca por palavra-chave sem acento e sem diferenciar maiúsculas (RN19). As expressões são as mesmas da consulta, senão o índice não é usado. |
| `refresh_tokens (user_id)` | Logout de todas as sessões |
| `conversations (client_id, last_message_at DESC)` e `(provider_id, last_message_at DESC)` | Lista de conversas de cada lado (US16) |
| `messages (conversation_id, created_at DESC)` | Mensagens de uma conversa, paginadas pela data |
| `post_likes (user_id)` | Remoção das curtidas ao excluir a conta (RN22) |

> `unaccent()` não é `IMMUTABLE` e por isso não pode ser usada direto em índice. A migration cria um wrapper `f_unaccent()` imutável — detalhe clássico que vale citar em entrevista.

---

## 5. Consistência da média de avaliações

Ao criar, editar ou excluir uma avaliação, o serviço executa, **na mesma transação**:

```sql
UPDATE provider_profiles p
SET rating_avg   = COALESCE(s.avg, 0),
    rating_count = s.cnt
FROM (SELECT ROUND(AVG(rating)::numeric, 1) AS avg, COUNT(*) AS cnt
      FROM reviews WHERE provider_id = :providerId) s
WHERE p.user_id = :providerId;
```

Recalcular a partir de `reviews` (em vez de somar/subtrair incrementalmente) evita que a média "derive" com o tempo por causa de concorrência ou bugs: a fonte da verdade continua sendo a tabela `reviews`.

Antes de gravar a avaliação, o serviço trava a linha do prestador (`SELECT ... FOR UPDATE`). Sem a trava, duas avaliações simultâneas no mesmo prestador poderiam recalcular a média cada uma sem enxergar a outra, já que no `READ COMMITTED` a subconsulta não vê o que a outra transação ainda não gravou. Com a trava, a segunda espera a primeira terminar e já calcula com as duas.

---

## 6. Plano de migrations (Flyway)

| Versão | Conteúdo | Sprint |
|---|---|---|
| `V1__create_extensions.sql` | `pg_trgm`, `unaccent` e função `f_unaccent()` | 1 |
| `V2__create_users.sql` | `users` | 1 |
| `V3__create_auth_tokens.sql` | `refresh_tokens`, `password_reset_tokens` | 1 |
| `V4__create_categories.sql` | `categories` + carga inicial | 1 |
| `V5__create_provider_profiles.sql` | `provider_profiles` + índices | 1 |
| `V6__create_posts.sql` | `posts`, `post_images` + índices | 2 |
| `V7__create_reviews.sql` | `reviews` + índices | 3 |
| `V8__create_search_indexes.sql` | Índices GIN de busca textual | 4 |
| `V9__expand_categories.sql` | 107 profissões, sinônimos e destaques | 5 |
| `V10__create_conversations.sql` | `conversations`, `messages` + índices | 5 |
| `V11__create_post_likes.sql` | `post_likes` + índice | 5 |

Cada tabela nasce na sprint em que é usada — não se cria schema "adiantado".
