package br.edu.ifsp.labreserva.web;

import br.edu.ifsp.labreserva.service.Servicos;

/** Serviços da aplicação web, criados uma vez com o DataSource obtido por JNDI. */
public final class Aplicacao {

    private static volatile Servicos servicos;

    private Aplicacao() {}

    public static Servicos servicos() {
        Servicos s = servicos;
        if (s == null) {
            synchronized (Aplicacao.class) {
                s = servicos;
                if (s == null) {
                    s = new Servicos(DataSourceJndi.obter());
                    servicos = s;
                }
            }
        }
        return s;
    }
}
