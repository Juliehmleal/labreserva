package br.edu.ifsp.labreserva.dao;

import br.edu.ifsp.labreserva.model.Laboratorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso à tabela laboratorios. Todo SQL usa PreparedStatement (J02). */
public class LaboratorioDAO {

    private static final String COLUNAS =
            "SELECT id, codigo, nome, capacidade, recursos, ativo FROM laboratorios";

    private final Connection con;

    public LaboratorioDAO(Connection con) {
        this.con = con;
    }

    public List<Laboratorio> listarTodos() throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUNAS + " ORDER BY codigo")) {
            return lista(ps);
        }
    }

    public List<Laboratorio> listarAtivos() throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUNAS + " WHERE ativo = TRUE ORDER BY codigo")) {
            return lista(ps);
        }
    }

    public Optional<Laboratorio> buscarPorId(long id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUNAS + " WHERE id = ?")) {
            ps.setLong(1, id);
            return primeiro(ps);
        }
    }

    public Optional<Laboratorio> buscarPorCodigo(String codigo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUNAS + " WHERE codigo = ?")) {
            ps.setString(1, codigo);
            return primeiro(ps);
        }
    }

    /** J04: insere e devolve o mesmo objeto com o id gerado pelo banco. */
    public Laboratorio inserir(Laboratorio l) throws SQLException {
        String sql = "INSERT INTO laboratorios (codigo, nome, capacidade, recursos, ativo) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getCodigo());
            ps.setString(2, l.getNome());
            ps.setInt(3, l.getCapacidade());
            ps.setString(4, l.getRecursos());
            ps.setBoolean(5, l.isAtivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) l.setId(keys.getLong(1));
            }
            return l;
        }
    }

    /** Atualiza todos os campos editáveis, inclusive a ativação. Devolve false se o id não existe. */
    public boolean atualizar(Laboratorio l) throws SQLException {
        String sql = "UPDATE laboratorios SET codigo = ?, nome = ?, capacidade = ?, recursos = ?, ativo = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, l.getCodigo());
            ps.setString(2, l.getNome());
            ps.setInt(3, l.getCapacidade());
            ps.setString(4, l.getRecursos());
            ps.setBoolean(5, l.isAtivo());
            ps.setLong(6, l.getId());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * J05: trava a linha do laboratório até o fim da transação (SELECT ... FOR UPDATE).
     * Duas requisições para o mesmo laboratório entram em fila aqui; a segunda só verifica
     * conflito depois do commit da primeira, e por isso não surgem duas reservas na mesma faixa.
     * Devolve false se o laboratório não existe.
     */
    public boolean bloquear(long id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM laboratorios WHERE id = ? FOR UPDATE")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Laboratorio> lista(PreparedStatement ps) throws SQLException {
        List<Laboratorio> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Optional<Laboratorio> primeiro(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    private Laboratorio mapear(ResultSet rs) throws SQLException {
        Laboratorio l = new Laboratorio();
        l.setId(rs.getLong("id"));
        l.setCodigo(rs.getString("codigo"));
        l.setNome(rs.getString("nome"));
        l.setCapacidade(rs.getInt("capacidade"));
        l.setRecursos(rs.getString("recursos"));
        l.setAtivo(rs.getBoolean("ativo"));
        return l;
    }
}
