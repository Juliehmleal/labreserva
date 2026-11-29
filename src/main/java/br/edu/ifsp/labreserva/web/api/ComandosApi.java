package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.web.api.comandos.AgendaPublicaComando;
import br.edu.ifsp.labreserva.web.api.comandos.DashboardComando;
import br.edu.ifsp.labreserva.web.api.comandos.LaboratorioComandos;
import br.edu.ifsp.labreserva.web.api.comandos.LoginComando;
import br.edu.ifsp.labreserva.web.api.comandos.LogoutComando;
import br.edu.ifsp.labreserva.web.api.comandos.MeComando;
import br.edu.ifsp.labreserva.web.api.comandos.ReservaComandos;

/**
 * W05: registro de todos os Commands da API /api/* (tabela 5.2). Para um endpoint novo, crie
 * o Command e acrescente uma linha aqui; o FrontController não muda.
 */
public final class ComandosApi {

    private ComandosApi() {}

    public static RegistroComandos criar() {
        return new RegistroComandos()
                // autenticação
                .registrar("POST", "/auth/login", new LoginComando())
                .registrar("POST", "/auth/logout", new LogoutComando())
                .registrar("GET", "/auth/me", new MeComando())
                // laboratórios
                .registrar("GET", "/laboratorios", new LaboratorioComandos.Listar())
                .registrar("POST", "/laboratorios", new LaboratorioComandos.Criar())
                .registrar("PUT", "/laboratorios/{id}", new LaboratorioComandos.Atualizar())
                // reservas
                .registrar("GET", "/reservas", new ReservaComandos.Listar())
                .registrar("POST", "/reservas", new ReservaComandos.Criar())
                .registrar("POST", "/reservas/recorrentes", new ReservaComandos.CriarRecorrente())
                .registrar("DELETE", "/reservas/{id}", new ReservaComandos.Cancelar())
                .registrar("PATCH", "/reservas/{id}/aprovar", new ReservaComandos.Aprovar())
                .registrar("PATCH", "/reservas/{id}/recusar", new ReservaComandos.Recusar())
                // dashboard e agenda pública
                .registrar("GET", "/dashboard", new DashboardComando())
                .registrar("GET", "/publico/agenda", new AgendaPublicaComando());
    }
}
