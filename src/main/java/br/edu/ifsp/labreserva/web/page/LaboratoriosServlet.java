package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Laboratorio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Página /admin/laboratorios: lista, cadastro, edição e ativação de laboratórios. */
@WebServlet("/admin/laboratorios")
public class LaboratoriosServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = longOuNull(req.getParameter("id"));
        Laboratorio form = id == null ? novoLaboratorio() : servicos().laboratorios().buscar(id);
        mostrar(req, resp, form);
    }

    protected void mostrar(HttpServletRequest req, HttpServletResponse resp, Laboratorio form)
            throws ServletException, IOException {
        req.setAttribute("laboratorios", servicos().laboratorios().listar(false));
        req.setAttribute("form", form);
        exibir(req, resp, "admin/laboratorios", "Laboratórios");
    }

    protected static Laboratorio novoLaboratorio() {
        Laboratorio l = new Laboratorio();
        l.setAtivo(true);
        l.setCapacidade(20);
        return l;
    }
}
