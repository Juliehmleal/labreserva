package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Página /reservas/nova: formulário de reserva. Professor e admin veem a opção de recorrência. */
@WebServlet("/reservas/nova")
public class NovaReservaServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Valores vindos da agenda (clique numa faixa livre) pré-preenchem o formulário.
        req.setAttribute("form_lab", req.getParameter("lab"));
        req.setAttribute("form_data", req.getParameter("data"));
        req.setAttribute("form_inicio", req.getParameter("inicio"));
        req.setAttribute("form_fim", req.getParameter("fim"));
        req.setAttribute("form_participantes", "1");
        req.setAttribute("form_semanas", "2");
        mostrarFormulario(req, resp);
    }

    protected void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("laboratorios", servicos().laboratorios().listar(true));
        req.setAttribute("podeRecorrencia", usuario(req).getPerfil().podeReservarRecorrente());
        req.setAttribute("horasInicio", horas(7, 22));
        req.setAttribute("horasFim", horas(8, 23));
        exibir(req, resp, "nova-reserva", "Nova reserva");
    }

    private static List<String> horas(int de, int ate) {
        List<String> lista = new ArrayList<>();
        for (int h = de; h <= ate; h++) lista.add(String.format("%02d:00", h));
        return lista;
    }
}
