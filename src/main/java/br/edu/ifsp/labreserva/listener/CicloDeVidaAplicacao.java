package br.edu.ifsp.labreserva.listener;

import br.edu.ifsp.labreserva.web.DataSourceJndi;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.time.LocalDateTime;

/**
 * F06: na subida, testa o acesso ao banco pelo DataSource do Tomcat e registra o resultado;
 * no encerramento, registra a parada. A conexão de teste volta ao pool (try-with-resources).
 */
@WebListener
public class CicloDeVidaAplicacao implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("[LabReserva] Iniciando em " + LocalDateTime.now());
        try (Connection con = DataSourceJndi.obter().getConnection()) {
            DatabaseMetaData meta = con.getMetaData();
            boolean valida = con.isValid(5);
            System.out.printf("[LabReserva] Banco %s: %s %s em %s%n",
                    valida ? "acessível" : "NÃO respondeu",
                    meta.getDatabaseProductName(), meta.getDatabaseProductVersion(), meta.getURL());
        } catch (Exception e) {
            System.err.println("[LabReserva] FALHA ao acessar o banco na subida: " + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("[LabReserva] Aplicação encerrada em " + LocalDateTime.now());
    }
}
