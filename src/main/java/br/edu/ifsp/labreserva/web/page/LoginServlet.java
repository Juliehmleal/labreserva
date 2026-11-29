package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.web.SessaoUsuario;
import br.edu.ifsp.labreserva.web.StatusHttp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Página /login. */
@WebServlet("/login")
public class LoginServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuario(req) != null) {
            redirecionar(req, resp, "/agenda");
            return;
        }
        exibir(req, resp, "login", "Entrar");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");
        try {
            UsuarioSessao u = servicos().auth().login(email, senha);
            SessaoUsuario.iniciar(req, u);
            redirecionar(req, resp, "/agenda");
        } catch (LabReservaException e) {
            req.setAttribute("erros", List.of(e.getMessage()));
            req.setAttribute("form_email", email);
            resp.setStatus(StatusHttp.de(e));
            exibir(req, resp, "login", "Entrar");
        }
    }
}
