# Servify — Web

Frontend do Servify em React + TypeScript + Vite + Tailwind CSS.

## Como executar

```bash
npm install
npm run dev        # http://localhost:5173
```

| Script                 | O que faz                             |
| ---------------------- | ------------------------------------- |
| `npm run dev`          | Servidor de desenvolvimento           |
| `npm run build`        | Checa tipos e gera o build em `dist/` |
| `npm run lint`         | Lint com oxlint                       |
| `npm run format`       | Formata o código com Prettier         |
| `npm run format:check` | Verifica a formatação (usado no CI)   |

As chamadas para `/api` são encaminhadas ao backend (`http://localhost:8080`) pelo proxy do Vite.
