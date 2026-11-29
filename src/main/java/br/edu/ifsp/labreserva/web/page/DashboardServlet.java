package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.listener.UsuariosOnline;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/** Página /admin/dashboard: visão agregada (D02). */
@WebServlet("/admin/dashboard")
public class DashboardServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate dia = dataOuNull(req.getParameter("semana"));
        if (dia == null) dia = LocalDate.now(ReservaServiceImpl.ZONA);
        int online = UsuariosOnline.quantidade(getServletContext());
        req.setAttribute("dash", servicos().dashboard().montar(usuario(req), dia, online));
        exibir(req, resp, "admin/dashboard", "Dashboard");
    }
}
