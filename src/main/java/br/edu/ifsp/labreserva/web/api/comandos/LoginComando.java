package br.edu.ifsp.labreserva.web.api.comandos;

import br.edu.ifsp.labreserva.dto.LoginDTO;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.web.SessaoUsuario;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import java.io.IOException;

/** POST /api/auth/login {"email","senha"}: 200 com o usuário, ou 401 com a mesma mensagem para qualquer falha. */
public class LoginComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) throws IOException {
        LoginDTO in = ctx.corpo(LoginDTO.class);
        UsuarioSessao u = ctx.servicos().auth().login(in.email, in.senha);
        SessaoUsuario.iniciar(ctx.requisicao(), u);   // S02: novo id de sessão
        ctx.ok(u);
    }
}
