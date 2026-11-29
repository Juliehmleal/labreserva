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

    /** J04: insere e devolve o mesmo objeto, agora com o id gerado pelo banco. */
    public Reserva inserir(Reserva r) throws SQLException {
        String sql = """
                INSERT INTO reservas (laboratorio_id, usuario_id, data, hora_inicio, hora_fim,
                                      participantes, finalidade, status, grupo_recorrencia)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getLaboratorioId());
            ps.setLong(2, r.getUsuarioId());
            ps.setDate(3, Date.valueOf(r.getData()));
            ps.setTime(4, Time.valueOf(r.getHoraInicio()));
            ps.setTime(5, Time.valueOf(r.getHoraFim()));
            ps.setInt(6, r.getParticipantes());
            ps.setString(7, r.getFinalidade());
            ps.setString(8, r.getStatus().name());
            ps.setString(9, r.getGrupoRecorrencia());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getLong(1));
            }
            return r;
        }
    }

    /**
     * J03: agenda de um laboratório em um intervalo de datas. Só entram as reservas
     * ativas (PENDENTE e CONFIRMADA), porque são as que ocupam a faixa.
     */
    public List<Reserva> agenda(long labId, LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = SELECT_BASE + """
                 WHERE r.laboratorio_id = ?
                   AND r.data BETWEEN ? AND ?
                   AND r.status IN ('PENDENTE','CONFIRMADA')
                 ORDER BY r.data, r.hora_inicio
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, labId);
            ps.setDate(2, Date.valueOf(inicio));
            ps.setDate(3, Date.valueOf(fim));
            return executar(ps);
        }
    }

    /** J03: reservas de um usuário, das mais recentes para as mais antigas. */
    public List<Reserva> doUsuario(long usuarioId) throws SQLException {
        String sql = SELECT_BASE + " WHERE r.usuario_id = ? ORDER BY r.data DESC, r.hora_inicio DESC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            return executar(ps);
        }
    }

    /** J03: reservas pendentes de aprovação, na ordem em que acontecem. */
    public List<Reserva> pendentes() throws SQLException {
        String sql = SELECT_BASE + " WHERE r.status = ? ORDER BY r.data, r.hora_inicio";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, StatusReserva.PENDENTE.name());
            return executar(ps);
        }
    }

    /**
     * Todas as reservas, com filtros opcionais de status e laboratório (null = sem filtro).
     * O SQL é fixo: o filtro desligado vira "? IS NULL", então nenhum valor é concatenado.
     */
    public List<Reserva> listar(StatusReserva status, Long labId) throws SQLException {
        String sql = SELECT_BASE + """
                 WHERE (? IS NULL OR r.status = ?)
                   AND (? IS NULL OR r.laboratorio_id = ?)
                 ORDER BY r.data DESC, r.hora_inicio DESC
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            String s = status == null ? null : status.name();
            ps.setString(1, s);
            ps.setString(2, s);
            ps.setObject(3, labId, Types.BIGINT);
            ps.setObject(4, labId, Types.BIGINT);
            return executar(ps);
        }
    }

    /**
     * J03: reservas ativas do laboratório que se sobrepõem à faixa [inicio, fim).
     * Sobreposição: inicio_existente < fim_novo AND fim_existente > inicio_novo.
     * Uma reserva que termina às 10:00 e outra que começa às 10:00 não se sobrepõem.
     * idIgnorado exclui a própria reserva (usado na aprovação); use 0 para não excluir nenhuma.
     */
    public List<Reserva> sobrepostas(long labId, LocalDate data, LocalTime inicio, LocalTime fim,
                                     long idIgnorado) throws SQLException {
        String sql = SELECT_BASE + """
                 WHERE r.laboratorio_id = ?
                   AND r.data = ?
                   AND r.status IN ('PENDENTE','CONFIRMADA')
                   AND r.hora_inicio < ?
                   AND r.hora_fim    > ?
                   AND r.id <> ?
                 ORDER BY r.hora_inicio
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, labId);
            ps.setDate(2, Date.valueOf(data));
            ps.setTime(3, Time.valueOf(fim));
            ps.setTime(4, Time.valueOf(inicio));
            ps.setLong(5, idIgnorado);
            return executar(ps);
        }
    }

    public boolean existeConflito(long labId, LocalDate data, LocalTime inicio, LocalTime fim,
                                  long idIgnorado) throws SQLException {
        return !sobrepostas(labId, data, inicio, fim, idIgnorado).isEmpty();
    }

    /** Conta as reservas ativas do usuário a partir de uma data (limite de 2 para alunos). */
    public int contarFuturasAtivas(long usuarioId, LocalDate desde) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM reservas
                 WHERE usuario_id = ?
                   AND status IN ('PENDENTE','CONFIRMADA')
                   AND data >= ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            ps.setDate(2, Date.valueOf(desde));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Altera o status de uma reserva. Devolve false se o id não existe. */
    public boolean atualizarStatus(long id, StatusReserva status) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE reservas SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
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
