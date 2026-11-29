package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.web.Cookies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** Página /agenda: grade da semana de um laboratório, com navegação entre semanas. */
@WebServlet("/agenda")
public class AgendaServlet extends PaginaBase {

    static final String COOKIE_ULTIMO_LAB = "ultimoLab";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Laboratorio> labs = servicos().laboratorios().listar(true);
        req.setAttribute("laboratorios", labs);
        if (labs.isEmpty()) {
            exibir(req, resp, "agenda", "Agenda");
            return;
        }

        Laboratorio lab = escolherLaboratorio(req, labs);
        // S05: guarda o laboratório consultado para a agenda reabrir nele na próxima visita.
        Cookies.gravar(req, resp, COOKIE_ULTIMO_LAB, lab.getId().toString(), Cookies.TRINTA_DIAS);
        LocalDate dia = dataOuNull(req.getParameter("semana"));
        if (dia == null) dia = LocalDate.now(ReservaServiceImpl.ZONA);
        LocalDate segunda = GradeSemana.inicioDaSemana(dia);

        List<Reserva> reservas = servicos().reservas().agenda(lab.getId(), segunda, segunda.plusDays(4));
        req.setAttribute("laboratorio", lab);
        req.setAttribute("grade", new GradeSemana(segunda, reservas));
        exibir(req, resp, "agenda", "Agenda " + lab.getCodigo());
    }

    /**
     * Laboratório pedido no parâmetro lab; sem parâmetro, o último consultado (cookie, S05);
     * sem nenhum dos dois, ou se ele estiver inativo, o primeiro ativo.
     */
    protected Laboratorio escolherLaboratorio(HttpServletRequest req, List<Laboratorio> labs) {
        Long id = longOuNull(req.getParameter("lab"));
        if (id == null) id = longOuNull(Cookies.ler(req, COOKIE_ULTIMO_LAB));
        if (id != null) {
            for (Laboratorio l : labs) if (l.getId().equals(id)) return l;
        }
        return labs.get(0);
    }
}
