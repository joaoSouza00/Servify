# ADR-002 — Autenticação com JWT e refresh token

- **Status:** Aceita
- **Data:** 03/12/2026
- **Autor:** João Souza

## Contexto

A API precisa autenticar Clientes e Prestadores (RF01–RF04) e autorizar ações por papel (RN07, RN13). Requisitos relevantes:

- autenticação stateless (RNF02), para a API escalar horizontalmente e servir também um futuro app mobile;
- possibilidade de encerrar sessões (logout) e revogar acesso;
- proteção contra força bruta no login (RNF04);
- segredos fora do repositório (RNF05).

## Decisão

1. **Access token JWT** assinado com HMAC-SHA256, validade de **15 minutos**. Carrega apenas o `id` do usuário (`sub`) e o papel (`role`).
2. **Refresh token opaco** (valor aleatório de 256 bits), validade de **7 dias**, salvo no banco **apenas como hash SHA-256** (tabela `refresh_tokens`).
3. **Rotação:** a cada renovação, o refresh token usado é revogado e um novo é emitido. Se um token já revogado for reapresentado, todas as sessões do usuário são revogadas (indício de roubo).
4. **No frontend:** o access token fica só em memória; o refresh token vai em cookie `HttpOnly`, `Secure`, `SameSite=Strict`, inacessível ao JavaScript.
5. **Senhas** com BCrypt (custo 12) (RNF01).
6. **Limite de tentativas de login:** 5 tentativas **erradas** por e-mail numa janela deslizante de 15 minutos, controlado em memória com Caffeine (RNF04). A resposta 429 traz o cabeçalho `Retry-After`. Um login correto zera o contador.
7. A chave de assinatura do JWT vem da variável de ambiente `JWT_SECRET`.

## Alternativas consideradas

- **Sessão no servidor (cookie de sessão do Spring):** mais simples e revogável, mas exige estado compartilhado entre instâncias e não serve bem a um app mobile.
- **Apenas JWT, sem refresh token:** um token de longa duração não pode ser revogado antes de expirar; um de curta duração obriga o usuário a logar o tempo todo.
- **Guardar tokens no `localStorage`:** fica exposto a qualquer script injetado (XSS). Descartado.
- **Bucket4j para o limite de tentativas** (escolha inicial desta ADR): o token bucket conta todas as requisições, mas a regra conta só as tentativas erradas e precisa zerar o contador quando o login dá certo. Uma janela deslizante com Caffeine expressa a regra diretamente, em poucas linhas e sem dependência a mais.
- **Provedor externo (Keycloak, Auth0):** robusto, mas a implementação própria é parte do aprendizado demonstrado no portfólio e evita dependência e custo no MVP.

## Consequências

- **Positivas:** a validação de cada requisição não consulta o banco; logout e revogação funcionam pelo refresh token; um vazamento do banco não expõe tokens utilizáveis.
- **Negativas:** um access token roubado continua válido por até 15 minutos; o fluxo de renovação adiciona código no frontend (interceptor HTTP).
- **Pendências:** limpar periodicamente refresh tokens expirados (tarefa agendada).
