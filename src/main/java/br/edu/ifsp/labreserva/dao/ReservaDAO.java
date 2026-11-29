package br.edu.ifsp.labreserva.dao;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso à tabela reservas. Todo SQL usa PreparedStatement; nenhum valor é concatenado (J02). */
public class ReservaDAO {

    /** Base das consultas, com JOIN para trazer o código do laboratório e o nome do usuário. */
    private static final String SELECT_BASE = """
            SELECT r.id, r.laboratorio_id, r.usuario_id, r.data, r.hora_inicio, r.hora_fim,
                   r.participantes, r.finalidade, r.status, r.criada_em, r.grupo_recorrencia,
                   l.codigo AS codigo_lab, u.nome AS nome_usuario
              FROM reservas r
              JOIN laboratorios l ON l.id = r.laboratorio_id
              JOIN usuarios u     ON u.id = r.usuario_id
            """;

    private final Connection con;

    public ReservaDAO(Connection con) {
        this.con = con;
    }

    public Optional<Reserva> buscarPorId(long id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE r.id = ?")) {
            ps.setLong(1, id);
            List<Reserva> l = executar(ps);
            return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
        }
    }

    private List<Reserva> executar(PreparedStatement ps) throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getLong("id"));
        r.setLaboratorioId(rs.getLong("laboratorio_id"));
        r.setUsuarioId(rs.getLong("usuario_id"));
        r.setData(rs.getDate("data").toLocalDate());
        r.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        r.setHoraFim(rs.getTime("hora_fim").toLocalTime());
        r.setParticipantes(rs.getInt("participantes"));
        r.setFinalidade(rs.getString("finalidade"));
        r.setStatus(StatusReserva.valueOf(rs.getString("status")));
        r.setCriadaEm(rs.getTimestamp("criada_em").toLocalDateTime());
        r.setGrupoRecorrencia(rs.getString("grupo_recorrencia"));
        r.setCodigoLaboratorio(rs.getString("codigo_lab"));
        r.setNomeUsuario(rs.getString("nome_usuario"));
        return r;
    }
}
