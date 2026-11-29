package br.edu.ifsp.labreserva.web.api.comandos;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import java.io.IOException;

/** GET /api/auth/me: o usuário da sessão (id, nome e perfil; nunca a senha). */
public class MeComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) throws IOException {
        ctx.ok(ctx.usuario());
    }
}
