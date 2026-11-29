package br.edu.ifsp.labreserva.service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Executa uma operação em uma única transação: pega uma conexão, desliga o auto-commit,
 * roda a operação e faz commit ou rollback. Os DAOs recebem essa mesma conexão.
 *
 * N03: a conexão é aberta num try-with-resources, então volta ao pool (close) em qualquer
 * caminho, inclusive quando a operação, o commit ou o rollback lançam exceção. Antes de
 * devolvê-la, o auto-commit é religado para a próxima pessoa que pegar a conexão do pool.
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
                desfazer(con, e);
                throw e;
            } finally {
                religarAutoCommit(con);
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

    /** Uma falha no rollback não pode esconder o erro original: vira exceção suprimida. */
    private static void desfazer(Connection con, Exception original) {
        try {
            con.rollback();
        } catch (SQLException e) {
            original.addSuppressed(e);
        }
    }

    private static void religarAutoCommit(Connection con) {
        try {
            con.setAutoCommit(true);
        } catch (SQLException ignorada) {
            // a conexão será validada pelo pool (testOnBorrow) antes do próximo uso
        }
    }
}
