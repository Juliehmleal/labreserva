package br.edu.ifsp.labreserva.service;

import javax.sql.DataSource;

/**
 * L03: ponto único de criação dos serviços a partir de um DataSource.
 * Nenhuma classe do pacote service importa jakarta.servlet: a web passa o DataSource
 * do Tomcat (JNDI) e o importador de linha de comando passa o seu próprio.
 * As operações recebem o usuário autenticado como parâmetro, e não a requisição ou a sessão.
 */
public final class Servicos {

    private final AuthService auth;
    private final LaboratorioService laboratorios;
    private final ReservaService reservas;
    private final DashboardService dashboard;

    public Servicos(DataSource ds) {
        this.auth = new AuthServiceImpl(ds);
        this.laboratorios = new LaboratorioServiceImpl(ds);
        this.reservas = new ReservaServiceImpl(ds);
        this.dashboard = new DashboardServiceImpl(ds);
    }

    public AuthService auth() { return auth; }
    public LaboratorioService laboratorios() { return laboratorios; }
    public ReservaService reservas() { return reservas; }
    public DashboardService dashboard() { return dashboard; }
}
