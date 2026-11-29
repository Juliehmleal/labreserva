package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Página /minhas-reservas: reservas do usuário com status e botão de cancelar quando permitido. */
@WebServlet("/minhas-reservas")
public class MinhasReservasServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao u = usuario(req);
        List<Reserva> reservas = servicos().reservas().minhasReservas(u);

        // A regra de quem pode cancelar fica no domínio (Reserva.podeSerCanceladaPor).
        LocalDateTime agora = LocalDateTime.now(ReservaServiceImpl.ZONA);
        Set<Long> cancelaveis = new HashSet<>();
        for (Reserva r : reservas)
            if (r.podeSerCanceladaPor(u.getPerfil(), u.getId(), agora)) cancelaveis.add(r.getId());

        req.setAttribute("reservas", reservas);
        req.setAttribute("cancelaveis", cancelaveis);
        exibir(req, resp, "minhas-reservas", "Minhas reservas");
    }

    /** W03: cancelar é um POST que sempre termina em redirect, com a mensagem numa flash. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = longOuNull(req.getParameter("id"));
        try {
            if (id == null) throw new DadosInvalidosException("Reserva não informada.");
            servicos().reservas().cancelar(usuario(req), id);
            Flash.sucesso(req, "Reserva #" + id + " cancelada. A faixa foi liberada na agenda.");
        } catch (LabReservaException e) {
            Flash.erro(req, e.getMessage());
        }
        redirecionar(req, resp, "/minhas-reservas");
    }
}
