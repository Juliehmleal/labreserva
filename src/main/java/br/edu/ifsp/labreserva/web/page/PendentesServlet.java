package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.LabReservaException;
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

    /** W03: aprovar e recusar terminam em redirect para a lista, com a mensagem numa flash. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = longOuNull(req.getParameter("id"));
        String acao = req.getParameter("acao");
        try {
            if (id == null) throw new DadosInvalidosException("Reserva não informada.");
            if ("aprovar".equals(acao)) {
                servicos().reservas().aprovar(usuario(req), id);
                Flash.sucesso(req, "Reserva #" + id + " aprovada.");
            } else if ("recusar".equals(acao)) {
                servicos().reservas().recusar(usuario(req), id);
                Flash.sucesso(req, "Reserva #" + id + " recusada.");
            } else {
                throw new DadosInvalidosException("Ação desconhecida.");
            }
        } catch (LabReservaException e) {
            Flash.erro(req, e.getMessage());
        }
        redirecionar(req, resp, "/admin/pendentes");
    }
}
