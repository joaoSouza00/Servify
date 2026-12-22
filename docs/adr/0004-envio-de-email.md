# ADR-004 — Envio de e-mail pela API do Brevo

- **Status:** Aceita
- **Data:** 21/12/2026
- **Autor:** João Souza

## Contexto

A redefinição de senha (US15, RF05) envia um link por e-mail. O link vale 30 minutos e só pode ser usado uma vez. O envio precisa:

- ter custo zero no MVP e funcionar sem domínio próprio;
- não ser chamado pelos testes automatizados;
- não revelar, pela resposta da API, se um e-mail tem conta (evita enumeração de usuários).

## Decisão

1. O envio fica atrás da interface `PasswordResetMailer`.
2. Com `BREVO_API_KEY` configurada, a implementação `BrevoPasswordResetMailer` chama a API HTTP do **Brevo** (`POST /v3/smtp/email`). O remetente (`MAIL_FROM`) precisa ser um endereço verificado no painel do Brevo.
3. Sem a chave (desenvolvimento e testes), `LogPasswordResetMailer` escreve o link no log do backend.
4. O token é aleatório (256 bits) e o banco guarda só o hash SHA-256, como no refresh token (ADR-002). Um pedido novo invalida os links anteriores; ao redefinir a senha, todas as sessões são encerradas.
5. `POST /api/auth/password/forgot` responde sempre 202. Uma falha no envio é registrada no log e não muda a resposta.

## Alternativas consideradas

- **Resend:** API simples, mas no plano gratuito só envia para o próprio e-mail até haver um domínio verificado.
- **SMTP (Gmail ou outro):** exige senha de aplicativo e tem limites baixos; o SMTP costuma ser bloqueado em hospedagens gratuitas.
- **Spring Mail com SMTP do Brevo:** funciona, mas a API HTTP evita a dependência extra e a porta SMTP.

## Consequências

- **Positivas:** sem custo; trocar de provedor exige só uma nova implementação da interface; os testes usam uma implementação que guarda o link em memória.
- **Negativas:** dependência de um serviço externo; o plano gratuito do Brevo tem limite diário de envios.
