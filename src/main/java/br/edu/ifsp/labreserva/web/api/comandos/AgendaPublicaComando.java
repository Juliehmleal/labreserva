package br.edu.ifsp.labreserva.web.api.comandos;

import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import java.io.IOException;
import java.time.LocalDate;

/** GET /api/publico/agenda?lab=LAB01&data=AAAA-MM-DD: sem login (liberado no FiltroAutenticacao). */
public class AgendaPublicaComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) throws IOException {
        String lab = ctx.parametro("lab");
        if (lab == null) throw new DadosInvalidosException("Informe o código do laboratório em ?lab=, por exemplo LAB01.");
        LocalDate data = Montador.data(ctx.parametro("data"), "data");
        if (data == null) data = LocalDate.now(ReservaServiceImpl.ZONA);
        ctx.ok(ctx.servicos().reservas().agendaPublica(lab, data));
    }
}
