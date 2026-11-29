# labreserva
Trabalho ARQ WEB 2

## Arquitetura

### Cookie × sessão: último laboratório consultado (S05)

A agenda reabre no último laboratório consultado, guardado no cookie `ultimoLab` (HttpOnly, 30 dias), e não na sessão, porque:

- **É uma preferência do navegador, não um dado de segurança.** Saber o id do laboratório não dá acesso a nada; se alguém trocar o valor, o pior caso é abrir outro laboratório (o servidor confere se o id existe e está ativo).
- **Precisa sobreviver ao fim da sessão.** A sessão expira após 30 minutos sem uso e some no logout; o cookie continua lá na próxima visita, que é justamente quando a preferência é útil.
- **Não ocupa memória do servidor.** A sessão fica na memória do Tomcat para cada usuário; uma preferência que vale por 30 dias não deveria ficar lá.
- A sessão guarda só o que precisa de confiança e expiração curta: o usuário autenticado (`UsuarioSessao` com id, nome e perfil).

O cookie `lembrarEmail` (S04) segue a mesma lógica: guarda só o e-mail, por 30 dias, HttpOnly, e nunca a senha.

### Ordem dos filtros (F05)

A ordem é declarada no `web.xml` pelos `<filter-mapping>`, porque anotações `@WebFilter` não garantem ordem.

| # | Filtro | Mapeamento | Por que nesta posição |
|---|--------|-----------|------------------------|
| 1 | `FiltroEncoding` | `/*` | Precisa rodar antes de qualquer `getParameter`; depois da primeira leitura o Tomcat já decodificou os parâmetros e `setCharacterEncoding` não tem efeito. |
| 2 | `FiltroAuditoria` | `/*` | Fica por fora dos filtros de segurança para registrar também as respostas 401 e 403 que eles devolvem, e para medir a duração da requisição inteira. |
| 3 | `FiltroAutenticacao` | `/*` | Descobre se há usuário na sessão (sem criar sessão). Sem usuário: página vai para `/login`, API recebe 401 em JSON. |
| 4 | `FiltroAutorizacao` | `/admin/*`, `/api/*` | Depende do usuário garantido pelo filtro anterior; só então verifica se o perfil é `ADMIN`. Se viesse antes, não teria como distinguir 401 de 403. |
