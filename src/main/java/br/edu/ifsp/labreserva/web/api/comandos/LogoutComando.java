package br.edu.ifsp.labreserva.web.api.comandos;

import br.edu.ifsp.labreserva.web.SessaoUsuario;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

/** POST /api/auth/logout: invalida a sessão; 204. */
public class LogoutComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) {
        SessaoUsuario.encerrar(ctx.requisicao());
        ctx.semConteudo();
    }
}
