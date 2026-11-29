package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.web.api.comandos.AgendaPublicaComando;
import br.edu.ifsp.labreserva.web.api.comandos.DashboardComando;
import br.edu.ifsp.labreserva.web.api.comandos.MeComando;

/**
 * W05: registro de todos os Commands da API /api/*. Para um endpoint novo, crie o Command
 * e acrescente uma linha aqui; o FrontController não muda.
 */
public final class ComandosApi {

    private ComandosApi() {}

    public static RegistroComandos criar() {
        return new RegistroComandos()
                .registrar("GET", "/auth/me", new MeComando())
                .registrar("GET", "/dashboard", new DashboardComando())
                .registrar("GET", "/publico/agenda", new AgendaPublicaComando());
    }
}
