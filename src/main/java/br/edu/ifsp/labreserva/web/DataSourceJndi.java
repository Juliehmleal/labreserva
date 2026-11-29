package br.edu.ifsp.labreserva.web;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * N02: a aplicação web obtém o DataSource do Tomcat por lookup JNDI.
 * Nenhum código que roda no Tomcat usa DriverManager; o pool é do servidor (context.xml).
 */
public final class DataSourceJndi {

    public static final String NOME = "java:comp/env/jdbc/LabReservaDB";

    private static volatile DataSource dataSource;

    private DataSourceJndi() {}

    public static DataSource obter() {
        DataSource ds = dataSource;
        if (ds == null) {
            synchronized (DataSourceJndi.class) {
                ds = dataSource;
                if (ds == null) {
                    try {
                        ds = (DataSource) new InitialContext().lookup(NOME);
                    } catch (NamingException e) {
                        throw new IllegalStateException("DataSource " + NOME + " não encontrado. Confira o context.xml.", e);
                    }
                    dataSource = ds;
                }
            }
        }
        return ds;
    }
}
