package br.edu.ifsp.labreserva.web.api.comandos;

import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.listener.UsuariosOnline;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import java.io.IOException;
import java.time.LocalDate;

/** GET /api/dashboard[?semana=AAAA-MM-DD]: o mesmo DashboardDTO da página /admin/dashboard. */
public class DashboardComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) throws IOException {
        LocalDate dia = Montador.data(ctx.parametro("semana"), "semana");
        if (dia == null) dia = LocalDate.now(ReservaServiceImpl.ZONA);
        int online = UsuariosOnline.quantidade(ctx.requisicao().getServletContext());
        ctx.ok(ctx.servicos().dashboard().montar(ctx.usuario(), dia, online));
    }
}
