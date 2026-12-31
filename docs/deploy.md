# Deploy

O Servify roda em serviços com plano gratuito:

| Parte | Serviço | Arquivo de configuração |
|---|---|---|
| Frontend (React) | Vercel | `frontend/vercel.json` |
| API (Spring Boot, Docker) | Render | `render.yaml`, `backend/Dockerfile` |
| Banco (PostgreSQL 16) | Neon | — |
| Imagens | Cloudinary (ADR-003) | — |
| E-mail de redefinição de senha | Brevo (ADR-004) | — |

O navegador só conversa com o domínio da Vercel. As chamadas para `/api/**` são repassadas pela Vercel
para a API no Render (rewrite em `frontend/vercel.json`). Assim o cookie do refresh token, que é
`SameSite=Strict` (ADR-002), continua sendo do mesmo site e não é preciso liberar CORS.

```
navegador ──► Vercel ──/api/**──► Render (API) ──► Neon (PostgreSQL)
                                      │
                                      ├──► Cloudinary (imagens)
                                      └──► Brevo (e-mail)
```

## 1. Banco no Neon

1. Crie um projeto com **PostgreSQL 16** na região **AWS US East (N. Virginia)**, perto da API no Render.
2. Em **Connect**, copie o host, o nome do banco, o usuário e a senha.
3. Monte a URL JDBC: `jdbc:postgresql://<host>/<banco>?sslmode=require`.

As tabelas são criadas pelo Flyway na primeira vez que a API sobe.

## 2. API no Render

1. **New > Blueprint** e escolha o repositório. O Render lê o `render.yaml` e cria o serviço `servify-api`.
2. Preencha as variáveis pedidas:

| Variável | Valor |
|---|---|
| `DB_URL` | a URL JDBC do passo 1 |
| `DB_USER` / `DB_PASSWORD` | usuário e senha do Neon |
| `CLOUDINARY_URL` | painel do Cloudinary > API Keys (gere uma chave nova para produção) |
| `FRONTEND_URL` | endereço da Vercel, sem barra no final: `https://servify-omega.vercel.app` (usado no link do e-mail) |
| `BREVO_API_KEY` / `MAIL_FROM` | passo 4; sem eles, o link de redefinição só aparece no log |

O `JWT_SECRET` é gerado pelo próprio Render. O `DEMO_DATA` já vem como `true`: na primeira vez que a API
sobe, ela cria os prestadores e avaliações fictícios da demonstração (as fotos vão para o Cloudinary).
Se a carga falhar, a API continua no ar, o motivo vai para o log e ela tenta de novo no próximo início.

O `DEMO_PASSWORD` é a senha das contas fictícias. Escolha uma forte e não a publique. Trocar o valor muda a senha
das contas que já existem no próximo início da API.

3. Depois do deploy, confira:
   - `https://servify-api-fj5d.onrender.com/actuator/health` responde `{"status":"UP"}`;
   - `https://servify-api-fj5d.onrender.com/swagger-ui` abre a documentação.

Se o Render der outro endereço ao serviço, troque o destino do rewrite em `frontend/vercel.json`.

## 3. Frontend na Vercel

1. **Add New > Project** e importe o repositório.
2. **Root Directory:** `frontend`. O Vercel reconhece o Vite (build `npm run build`, saída `dist`).
3. Não há variáveis de ambiente: o frontend chama `/api` no próprio domínio.
4. Com o endereço final em mãos, atualize `FRONTEND_URL` no Render.

## 4. E-mail no Brevo

1. Crie a conta e, em **Senders, Domains & Dedicated IPs > Senders**, cadastre e verifique o e-mail remetente.
2. Em **SMTP & API > API Keys**, gere uma chave.
3. No Render, preencha `BREVO_API_KEY` com a chave e `MAIL_FROM` com o remetente verificado.

## Limitações do plano gratuito

- O Render desliga a API depois de 15 minutos sem acesso. A primeira requisição seguinte demora cerca de
  um minuto, enquanto ela sobe de novo.
- O Render apaga o disco a cada reinício: por isso, em produção, as imagens precisam do `CLOUDINARY_URL`.
- O Neon suspende o banco depois de 5 minutos parado e retoma na próxima consulta. O plano gratuito tem 1 GB de armazenamento.

## Rodar a imagem localmente

```bash
docker compose --profile app up -d --build
```

Sobe o banco e a API (porta 8080) com as variáveis do `.env`.
