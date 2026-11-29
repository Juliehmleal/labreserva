package br.edu.ifsp.labreserva.dao;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Acesso à tabela usuarios. A conexão vem de fora: quem controla a transação é o serviço. */
public class UsuarioDAO {

    private static final String COLUNAS = "SELECT id, nome, email, senha_hash, perfil FROM usuarios";

    private final Connection con;

    public UsuarioDAO(Connection con) {
        this.con = con;
    }

    public Optional<Usuario> buscarPorEmail(String email) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUNAS + " WHERE email = ?")) {
            ps.setString(1, email);
            return primeiro(ps);
        }
    }

    public Optional<Usuario> buscarPorId(long id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUNAS + " WHERE id = ?")) {
            ps.setLong(1, id);
            return primeiro(ps);
        }
    }

    private Optional<Usuario> primeiro(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        return u;
    }
}
