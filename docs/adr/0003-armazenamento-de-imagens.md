# ADR-003 — Armazenamento de imagens no Cloudinary

- **Status:** Aceita
- **Data:** 03/12/2026
- **Autor:** João Souza

## Contexto

Publicações têm de 1 a 5 imagens (JPEG, PNG ou WEBP, até 5 MB cada — RN08) e o perfil tem foto. As imagens precisam:

- ser servidas rápido, em tamanhos diferentes: miniatura no feed e tamanho completo no detalhe (RNF09);
- não ocupar o banco de dados nem o disco do servidor da aplicação;
- ter custo zero no MVP.

## Decisão

1. Usar o **Cloudinary** (plano gratuito) como armazenamento e CDN de imagens.
2. **Upload passando pelo backend:** o frontend envia `multipart/form-data` para a API; a API valida e então envia ao Cloudinary.
3. **Validação no backend:** tipo real do arquivo pelos primeiros bytes (*magic bytes*), não só pela extensão; tamanho máximo; quantidade de imagens por publicação.
4. O banco guarda apenas `url` e `public_id` (tabelas `post_images` e `provider_profiles`).
5. Tamanhos são gerados por **transformações na URL** do Cloudinary (ex.: `w_400,c_fill` para o feed), sem armazenar várias versões.
6. O acesso fica atrás de uma interface `ImageStorage`, com a implementação `CloudinaryImageStorage`. Trocar de provedor exige só uma nova implementação.
7. Credenciais em variáveis de ambiente (`CLOUDINARY_URL`) (RNF05).
8. Sem `CLOUDINARY_URL` (desenvolvimento sem conta e testes automatizados), a implementação `LocalImageStorage` grava numa pasta local servida em `/uploads/**`. Os testes nunca acessam o Cloudinary.

## Alternativas consideradas

- **AWS S3 + CloudFront:** padrão de mercado e muito flexível, mas exige configurar bucket, permissões e CDN, e gerar miniaturas por conta própria (ex.: Lambda). Custo e esforço maiores para o MVP.
- **Salvar no banco (`bytea`):** aumenta o banco, deixa backups lentos e não tem CDN.
- **Disco local do servidor:** não sobrevive a reimplantações em contêiner e não escala.
- **Upload direto do navegador para o Cloudinary (URL assinada):** tira a carga do backend, mas dificulta garantir as regras de negócio (RN08) antes do envio. Pode ser adotado depois, se o tráfego crescer.

## Consequências

- **Positivas:** CDN e redimensionamento prontos; a regra RN08 é garantida em um ponto só; o provedor pode ser trocado sem mudar as regras de negócio.
- **Negativas:** o upload consome banda e memória do backend; dependência de um serviço externo e dos limites do plano gratuito.
- **Pendências:** definir o que acontece com as imagens quando uma publicação é excluída (soft delete, RN12) — por padrão, ficam no Cloudinary até uma rotina de limpeza.
