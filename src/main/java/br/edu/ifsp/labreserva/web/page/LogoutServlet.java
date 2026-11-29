package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.web.SessaoUsuario;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** /logout: invalida a sessão e volta ao login. Só POST, para um link ou imagem não deslogar ninguém. */
@WebServlet("/logout")
public class LogoutServlet extends PaginaBase {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessaoUsuario.encerrar(req);
        redirecionar(req, resp, "/login");
    }
}
