package br.edu.ifsp.labreserva.service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Executa uma operação em uma única transação: pega uma conexão, desliga o auto-commit,
 * roda a operação e faz commit ou rollback. Os DAOs recebem essa mesma conexão.
 */
public final class Transacao {

    private Transacao() {}

    @FunctionalInterface
    public interface Operacao<T> {
        T executar(Connection con) throws SQLException;
    }

    @FunctionalInterface
    public interface Acao {
        void executar(Connection con) throws SQLException;
    }

    public static <T> T executar(DataSource ds, Operacao<T> operacao) {
        try (Connection con = ds.getConnection()) {
            con.setAutoCommit(false);
            try {
                T resultado = operacao.executar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao acessar o banco de dados.", e);
        }
    }

    public static void atualizar(DataSource ds, Acao acao) {
        executar(ds, con -> {
            acao.executar(con);
            return null;
        });
    }
}
