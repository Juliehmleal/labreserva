package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Página /admin/pendentes: reservas pendentes com aprovar e recusar. */
@WebServlet("/admin/pendentes")
public class PendentesServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("reservas", servicos().reservas().pendentes(usuario(req)));
        exibir(req, resp, "admin/pendentes", "Pendentes");
    }
}
