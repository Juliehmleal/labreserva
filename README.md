# labreserva
Trabalho ARQ WEB 2

## Arquitetura

### Ordem dos filtros (F05)

A ordem é declarada no `web.xml` pelos `<filter-mapping>`, porque anotações `@WebFilter` não garantem ordem.

| # | Filtro | Mapeamento | Por que nesta posição |
|---|--------|-----------|------------------------|
| 1 | `FiltroEncoding` | `/*` | Precisa rodar antes de qualquer `getParameter`; depois da primeira leitura o Tomcat já decodificou os parâmetros e `setCharacterEncoding` não tem efeito. |
| 2 | `FiltroAuditoria` | `/*` | Fica por fora dos filtros de segurança para registrar também as respostas 401 e 403 que eles devolvem, e para medir a duração da requisição inteira. |
| 3 | `FiltroAutenticacao` | `/*` | Descobre se há usuário na sessão (sem criar sessão). Sem usuário: página vai para `/login`, API recebe 401 em JSON. |
| 4 | `FiltroAutorizacao` | `/admin/*`, `/api/*` | Depende do usuário garantido pelo filtro anterior; só então verifica se o perfil é `ADMIN`. Se viesse antes, não teria como distinguir 401 de 403. |
