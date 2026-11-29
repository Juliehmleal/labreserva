package br.edu.ifsp.labreserva.cli;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

/**
 * N02 / L05: o importador roda fora do Tomcat, onde não existe JNDI nem pool.
 * Este DataSource simples abre uma conexão por DriverManager a cada getConnection().
 * Ele só é usado pela linha de comando; o código que roda no Tomcat usa DataSourceJndi.
 *
 * Configuração (nessa ordem): propriedades de sistema -Dlabreserva.db.url / .user / .password,
 * ou variáveis de ambiente LABRESERVA_DB_URL / LABRESERVA_DB_USER / LABRESERVA_DB_PASSWORD.
 */
public class DataSourceLinhaDeComando implements DataSource {

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/labreserva?serverTimezone=America/Sao_Paulo&useSSL=false&allowPublicKeyRetrieval=true";

    private final String url;
    private final String usuario;
    private final String senha;

    public DataSourceLinhaDeComando(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    public static DataSourceLinhaDeComando doAmbiente() {
        return new DataSourceLinhaDeComando(
                config("labreserva.db.url", "LABRESERVA_DB_URL", URL_PADRAO),
                config("labreserva.db.user", "LABRESERVA_DB_USER", "root"),
                config("labreserva.db.password", "LABRESERVA_DB_PASSWORD", ""));
    }

    private static String config(String propriedade, String variavel, String padrao) {
        String v = System.getProperty(propriedade);
        if (v == null || v.isBlank()) v = System.getenv(variavel);
        return (v == null || v.isBlank()) ? padrao : v;
    }

    public String getUrl() { return url; }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    @Override
    public Connection getConnection(String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override public PrintWriter getLogWriter() { return DriverManager.getLogWriter(); }
    @Override public void setLogWriter(PrintWriter out) { DriverManager.setLogWriter(out); }
    @Override public void setLoginTimeout(int seconds) { DriverManager.setLoginTimeout(seconds); }
    @Override public int getLoginTimeout() { return DriverManager.getLoginTimeout(); }
    @Override public Logger getParentLogger() throws SQLFeatureNotSupportedException { throw new SQLFeatureNotSupportedException(); }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) return iface.cast(this);
        throw new SQLException("Não é um wrapper de " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) {
        return iface.isInstance(this);
    }
}
