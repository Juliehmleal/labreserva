package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.validator.ReservaValidator;
import br.edu.ifsp.labreserva.web.StatusHttp;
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

    private final ReservaValidator validator = new ReservaValidator();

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

    /**
     * W03 (PRG): erro de validação ou de regra volta ao formulário por forward, com as mensagens
     * e os campos preenchidos; sucesso responde com redirect e uma mensagem exibida uma vez.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao u = usuario(req);
        Reserva r = new Reserva();
        r.setLaboratorioId(longOuNull(req.getParameter("lab")));
        r.setData(dataOuNull(req.getParameter("data")));
        r.setHoraInicio(horaOuNull(req.getParameter("inicio")));
        r.setHoraFim(horaOuNull(req.getParameter("fim")));
        r.setParticipantes(intOuZero(req.getParameter("participantes")));
        r.setFinalidade(req.getParameter("finalidade"));
        boolean recorrente = "sim".equals(req.getParameter("recorrente"));
        int semanas = intOuZero(req.getParameter("semanas"));

        List<String> erros = validator.validar(r);   // W02: todas as mensagens de formato de uma vez
        if (recorrente && (semanas < 2 || semanas > 8))
            erros.add("A recorrência deve ter de 2 a 8 semanas.");
        if (!erros.isEmpty()) {
            voltarAoFormulario(req, resp, erros, 400);
            return;
        }

        try {
            String mensagem;
            if (recorrente) {
                List<Reserva> criadas = servicos().reservas().reservarRecorrente(u, r, semanas);
                mensagem = criadas.size() + " reservas recorrentes criadas a partir de " + r.getData() + ".";
            } else {
                Reserva criada = servicos().reservas().reservar(u, r);
                mensagem = "Reserva criada para " + criada.getData() + ", " + criada.getHoraInicio() + "–"
                        + criada.getHoraFim() + " (" + criada.getStatus() + ").";
            }
            Flash.sucesso(req, mensagem);
            redirecionar(req, resp, "/minhas-reservas");
        } catch (LabReservaException e) {
            voltarAoFormulario(req, resp, List.of(e.getMessage()), StatusHttp.de(e));
        }
    }

    private void voltarAoFormulario(HttpServletRequest req, HttpServletResponse resp, List<String> erros, int status)
            throws ServletException, IOException {
        req.setAttribute("erros", erros);
        req.setAttribute("form_lab", req.getParameter("lab"));
        req.setAttribute("form_data", req.getParameter("data"));
        req.setAttribute("form_inicio", req.getParameter("inicio"));
        req.setAttribute("form_fim", req.getParameter("fim"));
        req.setAttribute("form_participantes", req.getParameter("participantes"));
        req.setAttribute("form_finalidade", req.getParameter("finalidade"));
        req.setAttribute("form_recorrente", "sim".equals(req.getParameter("recorrente")));
        req.setAttribute("form_semanas", req.getParameter("semanas"));
        resp.setStatus(status);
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
