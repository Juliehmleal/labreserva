# Sobre o projeto

O **LabReserva** é o sistema de reserva de laboratórios do campus, feito como projeto final de Desenvolvimento Web 2.0 (IFSP Campus Araraquara). Alunos e professores consultam a agenda de cada laboratório e fazem reservas; o administrador aprova pedidos, cadastra laboratórios e acompanha um dashboard de uso. Uma API REST expõe as mesmas operações, e uma API pública mostra a agenda sem login, sem revelar quem reservou.

| Perfil | Pode | Limites |
|--------|------|---------|
| **ALUNO** | Consultar agendas, solicitar reservas, cancelar as suas | Reserva nasce `PENDENTE` e precisa de aprovação. Até 2 h por reserva. No máximo 2 reservas futuras ativas. |
| **PROFESSOR** | Tudo do aluno, mais reserva recorrente (2 a 8 semanas) | Reserva nasce `CONFIRMADA`. Até 4 h por reserva. |
| **ADMIN** | Tudo, mais aprovar, recusar, cadastrar laboratórios e ver o dashboard | Pode cancelar qualquer reserva, a qualquer momento. |

Regras gerais: segunda a sexta, das 07:00 às 23:00, em horas cheias; data futura e no máximo 30 dias à frente; participantes de 1 até a capacidade; laboratório inativo não recebe reservas; reservas ativas (`PENDENTE` ou `CONFIRMADA`) do mesmo laboratório não se sobrepõem; o dono cancela até 1 hora antes do início; finalidade de 5 a 200 caracteres.

## Tecnologias

| Item | Versão |
|------|--------|
| Banco de dados | **MySQL 8.0** |
| Java | 21 (`maven.compiler.release`) |
| Servidor | Apache Tomcat 11.0 (Jakarta Servlet 6.1, JSP 4.0) |
| Driver JDBC | `com.mysql:mysql-connector-j` 9.1.0 |
| JSTL | Jakarta Standard Tag Library 3.0 (`jakarta.servlet.jsp.jstl-api` 3.0.0 + implementação `org.glassfish.web:jakarta.servlet.jsp.jstl` 3.0.1) |
| JSON | Gson 2.11.0 |
| Pool de conexões | Tomcat DBCP2 (embutido no Tomcat), via JNDI |
| Build | Maven (WAR `labreserva.war`) |
| Testes da API | Postman (coleção v2.1) |

## Como executar

### 1. Banco

```bash
mysql -u root -p < schema.sql
```

O script apaga e recria o banco `labreserva`, cria as tabelas e insere os dados de teste. As datas das reservas de teste são relativas ao dia em que o script roda, então sempre existem reservas passadas e futuras, em todos os status.

### 2. `context.xml`

Edite `src/main/webapp/META-INF/context.xml` e troque `username` e `password` pelos do seu MySQL. **Não faça commit da senha real.** Para o Git ignorar a sua alteração local:

```bash
git update-index --skip-worktree src/main/webapp/META-INF/context.xml
```

O pool está configurado com `maxTotal=20`, `maxIdle=10`, `minIdle=2` e `maxWaitMillis=10000`.

### 3. Deploy no Tomcat

```bash
mvn clean package
cp target/labreserva.war $CATALINA_HOME/webapps/
```

Acesse <http://localhost:8080/labreserva>. No IntelliJ: *Run → Edit Configurations → + → Tomcat Server → Local*, aponte para o Tomcat 11 e adicione o artefato `labreserva:war exploded` em *Deployment*.

O driver do MySQL vai dentro do WAR (`WEB-INF/lib`). Se o Tomcat acusar `Cannot load JDBC driver class 'com.mysql.cj.jdbc.Driver'`, copie `mysql-connector-j-9.1.0.jar` para `$CATALINA_HOME/lib`.

Na subida, o console mostra o teste de conexão feito pelo listener (`[LabReserva] Banco acessível...`) e, a cada requisição, uma linha `[AUDITORIA]`.

### 4. Importador de linha de comando

Importa um CSV de reservas usando as credenciais de um administrador. Cada linha passa pela mesma operação de serviço da web (`ReservaService.reservar` ou `reservarRecorrente`), com todas as regras; o resultado de cada linha é mostrado e o importador continua após erros.

```bash
mvn -q compile dependency:copy-dependencies -DincludeScope=runtime
# Windows (PowerShell ou cmd): separador ;   Linux/macOS: separador :
java -cp "target/classes;target/dependency/*" -Dlabreserva.db.password=SUA_SENHA \
     br.edu.ifsp.labreserva.cli.ImportadorReservas exemplos/reservas-semestre.csv admin@ifsp.edu.br
```

A senha do administrador é pedida no console (ou pode ir como terceiro argumento). O arquivo `exemplos/reservas-semestre.csv` mostra o formato e tem linhas que falham de propósito (conflito, laboratório inativo, sábado, laboratório inexistente, capacidade). Ajuste as datas para os próximos 30 dias antes de rodar.

### Usuários de teste

Todos com a senha `senha123` (apenas para desenvolvimento).

| Perfil | E-mail |
|--------|--------|
| ADMIN | `admin@ifsp.edu.br` |
| PROFESSOR | `carlos@ifsp.edu.br` |
| PROFESSOR | `ana@ifsp.edu.br` |
| ALUNO | `pedro@aluno.ifsp.edu.br` |
| ALUNO | `maria@aluno.ifsp.edu.br` |
| ALUNO | `joao@aluno.ifsp.edu.br` |

Laboratórios: `LAB01` Redes, `LAB02` Programação, `LAB03` Eletrônica e `LAB04` Química (inativo).

## Arquitetura

### Camadas

```
Navegador ─► Filtros ─► Page Controller (web.page) ─► JSP (WEB-INF/jsp)
                               │
Cliente API ─► Filtros ─► FrontController ─► Command (web.api)
                               │
                               ▼
CLI (ImportadorReservas) ─► Service Layer (service) ─► DAO (dao) ─► MySQL
                               │                          ▲
                         Validators, DTOs,         Connection do DataSource
                         Montador (dto)            (JNDI no Tomcat, DriverManager na CLI)
```

| Pacote | Responsabilidade |
|--------|------------------|
| `model`, `model.enums` | Entidades `Usuario`, `Laboratorio`, `Reserva`; `Perfil` concentra as regras que dependem do perfil e `Reserva` a regra de prazo de cancelamento. |
| `dao` | Um DAO por entidade, só SQL com `PreparedStatement`. Recebem a `Connection` de quem controla a transação. |
| `validator` | `ReservaValidator` e `LaboratorioValidator` devolvem todas as mensagens de formato numa `List<String>`. |
| `service` | Contratos (`AuthService`, `LaboratorioService`, `ReservaService`, `DashboardService`), implementações, exceções e `Servicos` (fábrica). Nenhuma classe importa `jakarta.servlet`; toda operação recebe o usuário autenticado como parâmetro. |
| `dto` | DTOs de entrada e saída da API, do dashboard e da agenda pública; `Montador` é o único ponto de conversão entidade ↔ DTO. |
| `web.page` | Page Controllers, um servlet por página, com Post/Redirect/Get. |
| `web.api` | `FrontController` (`/api/*`), `RegistroComandos`, `ComandosApi` e os Commands. |
| `filter`, `listener` | Requisitos transversais e ciclo de vida. |
| `cli` | `ImportadorReservas`, que roda fora do Tomcat. |

As exceções da aplicação viram status HTTP num só lugar (`web.StatusHttp`): `DadosInvalidosException` 400, `NaoAutenticadoException` 401, `AcessoNegadoException` 403, `NaoEncontradoException` 404, `ConflitoHorarioException` 409, `RegraViolada` 422. Na API toda resposta de erro é `{"erro": "..."}`; na web, 403, 404 e 500 têm páginas próprias.

### Onde ficam as transações (J05 a J07)

Quem controla a transação é o **serviço**, nunca o DAO. A classe `service.Transacao` pega uma conexão do `DataSource`, desliga o auto-commit, executa a operação, faz `commit` ou `rollback` e devolve a conexão ao pool num `try-with-resources`. Os DAOs recebem essa mesma `Connection` no construtor, então todas as consultas e gravações de uma operação participam da mesma transação.

| Operação | Como fica atômica |
|----------|-------------------|
| `reservar` (J05) | `SELECT ... FOR UPDATE` na linha do laboratório (`LaboratorioDAO.bloquear`), depois as regras, a verificação de conflito e o `INSERT`, tudo na mesma transação. Duas requisições simultâneas para o mesmo laboratório ficam em fila no lock; a segunda só verifica o conflito depois do commit da primeira, e por isso recebe 409 em vez de gravar uma reserva duplicada. |
| `reservarRecorrente` (J06) | Mesmo lock; todas as semanas são verificadas antes de qualquer `INSERT`. Se uma falhar, nada é gravado e a mensagem lista as datas que falharam (409 se houve conflito de horário, 422 se foi outra regra). |
| `aprovar` (J07) | Trava o laboratório, relê a reserva (outro admin pode ter mudado o status), verifica de novo se a faixa conflita com uma reserva confirmada e só então muda o status para `CONFIRMADA`. |

A regra de sobreposição usa `hora_inicio < fim_novo AND hora_fim > inicio_novo`: uma reserva que termina às 10:00 e outra que começa às 10:00 não conflitam.

### Cookie × sessão: último laboratório consultado (S05)

A agenda reabre no último laboratório consultado, guardado no cookie `ultimoLab` (HttpOnly, 30 dias), e não na sessão, porque:

- **É uma preferência do navegador, não um dado de segurança.** Saber o id do laboratório não dá acesso a nada; se alguém trocar o valor, o pior caso é abrir outro laboratório (o servidor confere se o id existe e está ativo).
- **Precisa sobreviver ao fim da sessão.** A sessão expira após 30 minutos sem uso e some no logout; o cookie continua lá na próxima visita, que é justamente quando a preferência é útil.
- **Não ocupa memória do servidor.** A sessão fica na memória do Tomcat para cada usuário; uma preferência que vale por 30 dias não deveria ficar lá.
- A sessão guarda só o que precisa de confiança e expiração curta: o usuário autenticado (`UsuarioSessao` com id, nome e perfil).

O cookie `lembrarEmail` (S04) segue a mesma lógica: guarda só o e-mail, por 30 dias, HttpOnly, e nunca a senha.

### Conexões: JNDI no Tomcat e DriverManager no importador (N01 a N03)

- **Na aplicação web**, o `DataSource` `jdbc/LabReservaDB` é declarado no `META-INF/context.xml` e criado pelo Tomcat, com pool DBCP2. A classe `web.DataSourceJndi` faz o *lookup* em `java:comp/env/jdbc/LabReservaDB` uma única vez e entrega o mesmo `DataSource` para `service.Servicos`. Nenhum código que roda no Tomcat chama `DriverManager`.
- **No importador de linha de comando**, não existe Tomcat, então não existe JNDI nem o pool. O `cli.ImportadorReservas` cria um `cli.DataSourceLinhaDeComando`, uma implementação simples de `javax.sql.DataSource` que abre uma conexão por `DriverManager.getConnection` a cada pedido. URL, usuário e senha vêm das propriedades `-Dlabreserva.db.url`, `-Dlabreserva.db.user` e `-Dlabreserva.db.password` ou das variáveis de ambiente `LABRESERVA_DB_URL`, `LABRESERVA_DB_USER` e `LABRESERVA_DB_PASSWORD` (nunca de um arquivo versionado). Como os serviços dependem só da interface `DataSource`, o importador usa exatamente o mesmo `ReservaService` da web.
- **Devolução ao pool (N03).** Toda conexão é aberta num `try-with-resources` (`Transacao`, `CicloDeVidaAplicacao`), então o `close()`, que no pool significa devolver, acontece mesmo quando há exceção. Antes de devolver, `Transacao` religa o auto-commit, e uma falha no rollback é anexada à exceção original em vez de escondê-la.

### Ordem dos filtros (F05)

A ordem é declarada no `web.xml` pelos `<filter-mapping>`, porque anotações `@WebFilter` não garantem ordem.

| # | Filtro | Mapeamento | Por que nesta posição |
|---|--------|-----------|------------------------|
| 1 | `FiltroEncoding` | `/*` | Precisa rodar antes de qualquer `getParameter`; depois da primeira leitura o Tomcat já decodificou os parâmetros e `setCharacterEncoding` não tem efeito. |
| 2 | `FiltroAuditoria` | `/*` | Fica por fora dos filtros de segurança para registrar também as respostas 401 e 403 que eles devolvem, e para medir a duração da requisição inteira. |
| 3 | `FiltroAutenticacao` | `/*` | Descobre se há usuário na sessão (sem criar sessão). Sem usuário: página vai para `/login`, API recebe 401 em JSON. |
| 4 | `FiltroAutorizacao` | `/admin/*`, `/api/*` | Depende do usuário garantido pelo filtro anterior; só então verifica se o perfil é `ADMIN`. Se viesse antes, não teria como distinguir 401 de 403. |

## API e Postman

| Método | Endpoint | Acesso | Status |
|--------|----------|--------|--------|
| POST | `/api/auth/login` | todos | 200 · 401 |
| POST | `/api/auth/logout` | logado | 204 |
| GET | `/api/auth/me` | logado | 200 · 401 |
| GET | `/api/laboratorios` | logado | 200 |
| POST | `/api/laboratorios` | ADMIN | 201 · 400 · 403 |
| PUT | `/api/laboratorios/{id}` | ADMIN | 200 · 400 · 403 · 404 |
| GET | `/api/reservas?status=&lab=` | logado | 200 |
| POST | `/api/reservas` | logado | 201 · 400 · 409 · 422 |
| POST | `/api/reservas/recorrentes` | PROFESSOR/ADMIN | 201 · 400 · 403 · 409 · 422 |
| DELETE | `/api/reservas/{id}` | dono/ADMIN | 204 · 403 · 404 · 422 |
| PATCH | `/api/reservas/{id}/aprovar` | ADMIN | 204 · 403 · 404 · 409 |
| PATCH | `/api/reservas/{id}/recusar` | ADMIN | 204 · 403 · 404 |
| GET | `/api/dashboard` | ADMIN | 200 · 403 |
| GET | `/api/publico/agenda?lab=&data=` | sem login | 200 · 404 |

Exemplo de corpo de `POST /api/reservas` (o usuário vem da sessão, nunca do corpo; para recorrência, acrescente `"semanas": 2` a `8`):

```json
{
  "laboratorioId": 2,
  "data": "2026-12-10",
  "horaInicio": "19:00",
  "horaFim": "21:00",
  "participantes": 20,
  "finalidade": "Aula de programação web"
}
```

### Rodando a coleção

1. Recrie o banco com `schema.sql` (a coleção conta com os dados de teste recém-criados) e suba a aplicação.
2. No Postman: *Import* → selecione `postman/LabReserva.postman_collection.json` e `postman/LabReserva.postman_environment.json`.
3. Escolha o ambiente **LabReserva (local)** no canto superior direito. Se o contexto da aplicação não for `/labreserva`, ajuste `baseUrl`.
4. Clique com o botão direito na coleção → *Run collection* → *Run LabReserva*, mantendo a ordem.

A coleção tem uma pasta por recurso (Auth, Laboratórios, Reservas, Dashboard, Agenda pública) e 39 requisições, todas com teste de status na aba *Tests*, cobrindo 200, 201, 204, 400, 401, 403, 404, 409 e 422. O login é por sessão: o Postman guarda o cookie `JSESSIONID` e as requisições de login no meio da coleção trocam de usuário. As datas são calculadas no *pre-request* da coleção, então ela funciona em qualquer dia.

Resultado do Collection Runner:

![Resultado do Collection Runner](docs/postman-runner.png)

## Telas

| Página | Print |
|--------|-------|
| `/login` | ![Login](docs/telas/login.png) |
| `/agenda` | ![Agenda](docs/telas/agenda.png) |
| `/reservas/nova` | ![Nova reserva](docs/telas/nova-reserva.png) |
| `/minhas-reservas` | ![Minhas reservas](docs/telas/minhas-reservas.png) |
| `/admin/pendentes` | ![Pendentes](docs/telas/pendentes.png) |
| `/admin/laboratorios` | ![Laboratórios](docs/telas/laboratorios.png) |
| `/admin/dashboard` | ![Dashboard](docs/telas/dashboard.png) |

## Autores

| Nome completo | Prontuário | GitHub | Temas |
|---------------|-----------|--------|-------|
| Julie Hervias Mendes Leal | AQ3045757 | [@Juliehmleal](https://github.com/Juliehmleal) | J (JDBC, DAO e transações), W (padrões web) |
| Douglas Wallace Dias Faria dos Santos | AQ3037576 | [@Douglas-Wallace](https://github.com/Douglas-Wallace) | F (filtros e listeners), S (sessões e cookies), N (JNDI e pool) |
| Isabella Regina de Lima | AQ303755X | [@IsabellaReginadeLima](https://github.com/IsabellaReginadeLima) | L (Service Layer), D (DTO), A (API e Postman) |
