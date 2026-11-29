package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.web.Cookies;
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

    static final String COOKIE_EMAIL = "lembrarEmail";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuario(req) != null) {
            redirecionar(req, resp, "/agenda");
            return;
        }
        // S04: preenche o e-mail lembrado na visita anterior.
        String lembrado = Cookies.ler(req, COOKIE_EMAIL);
        if (lembrado != null) {
            req.setAttribute("form_email", lembrado);
            req.setAttribute("form_lembrar", true);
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
            // S04: "lembrar meu e-mail" guarda só o e-mail, por 30 dias, em cookie HttpOnly.
            if ("sim".equals(req.getParameter("lembrar")))
                Cookies.gravar(req, resp, COOKIE_EMAIL, email.trim().toLowerCase(), Cookies.TRINTA_DIAS);
            else
                Cookies.apagar(req, resp, COOKIE_EMAIL);
            redirecionar(req, resp, "/agenda");
        } catch (LabReservaException e) {
            req.setAttribute("erros", List.of(e.getMessage()));
            req.setAttribute("form_email", email);
            req.setAttribute("form_lembrar", "sim".equals(req.getParameter("lembrar")));
            resp.setStatus(StatusHttp.de(e));
            exibir(req, resp, "login", "Entrar");
        }
    }
}
