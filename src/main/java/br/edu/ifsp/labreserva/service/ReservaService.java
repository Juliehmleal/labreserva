package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.validator.ReservaValidator;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Regras de reserva da seção 2. Controla as transações; os DAOs só recebem a conexão. */
public class ReservaService {

    public static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(23, 0);
    private static final int ANTECEDENCIA_DIAS = 30;
    private static final int LIMITE_FUTURAS_ALUNO = 2;

    private final DataSource ds;
    private final Clock relogio;
    private final ReservaValidator validator = new ReservaValidator();

    public ReservaService(DataSource ds) {
        this(ds, Clock.system(ZONA));
    }

    public ReservaService(DataSource ds, Clock relogio) {
        this.ds = ds;
        this.relogio = relogio;
    }

    /**
     * J05: cria uma reserva de forma atômica. O laboratório é travado com FOR UPDATE,
     * as regras e o conflito são verificados e a inserção acontece na mesma transação.
     */
    public Reserva criar(UsuarioSessao usuario, Reserva r) {
        validarFormato(r);
        return Transacao.executar(ds, con -> {
            bloquearLaboratorio(con, r.getLaboratorioId());
            verificarRegras(con, usuario, r);
            ReservaDAO dao = new ReservaDAO(con);
            if (dao.existeConflito(r.getLaboratorioId(), r.getData(), r.getHoraInicio(), r.getHoraFim(), 0L))
                throw new ConflitoHorarioException("Horário já reservado para este laboratório.");
            if (usuario.getPerfil() == Perfil.ALUNO
                    && dao.contarFuturasAtivas(usuario.getId(), hoje()) >= LIMITE_FUTURAS_ALUNO)
                throw new RegraViolada("Alunos podem ter no máximo " + LIMITE_FUTURAS_ALUNO + " reservas futuras ativas.");
            r.setUsuarioId(usuario.getId());
            r.setStatus(statusInicial(usuario.getPerfil()));
            r.setGrupoRecorrencia(null);
            return dao.inserir(r);
        });
    }
    // ---------- Regras da seção 2 ----------

    private void bloquearLaboratorio(Connection con, Long labId) throws SQLException {
        if (!new LaboratorioDAO(con).bloquear(labId))
            throw new NaoEncontradoException("Laboratório não encontrado.");
    }

    /** Regras 1 a 3 e o limite de duração por perfil. Roda dentro da transação. */
    private void verificarRegras(Connection con, UsuarioSessao u, Reserva r) throws SQLException {
        Laboratorio lab = new LaboratorioDAO(con).buscarPorId(r.getLaboratorioId())
                .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));

        if (!lab.isAtivo())
            throw new RegraViolada("Laboratório inativo não recebe reservas.");
        if (r.getParticipantes() > lab.getCapacidade())
            throw new RegraViolada("Participantes excedem a capacidade do laboratório (" + lab.getCapacidade() + ").");

        LocalDate hoje = hoje();
        if (!r.getData().isAfter(hoje))
            throw new RegraViolada("A data da reserva deve ser futura.");
        if (r.getData().isAfter(hoje.plusDays(ANTECEDENCIA_DIAS)))
            throw new RegraViolada("A reserva pode ser feita com no máximo " + ANTECEDENCIA_DIAS + " dias de antecedência.");

        DayOfWeek dia = r.getData().getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY
                || r.getHoraInicio().isBefore(ABERTURA) || r.getHoraFim().isAfter(FECHAMENTO))
            throw new RegraViolada("Os laboratórios funcionam de segunda a sexta, das 07:00 às 23:00.");

        long horas = Duration.between(r.getHoraInicio(), r.getHoraFim()).toHours();
        if (horas > limiteHoras(u.getPerfil()))
            throw new RegraViolada("O limite para o seu perfil é de " + limiteHoras(u.getPerfil()) + " h por reserva.");
    }

    private void validarFormato(Reserva r) {
        List<String> erros = validator.validar(r);
        if (!erros.isEmpty())
            throw new DadosInvalidosException(String.join(" ", erros));
    }

    private LocalDate hoje() {
        return LocalDate.now(relogio);
    }

    private static StatusReserva statusInicial(Perfil perfil) {
        return perfil == Perfil.ALUNO ? StatusReserva.PENDENTE : StatusReserva.CONFIRMADA;
    }

    private static int limiteHoras(Perfil perfil) {
        return perfil == Perfil.ALUNO ? 2 : 4;
    }
}
