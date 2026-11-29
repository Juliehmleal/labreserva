package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dto.AgendaPublicaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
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
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Regras de reserva da seção 2. Controla as transações; os DAOs só recebem a conexão. */
public class ReservaServiceImpl implements ReservaService {

    public static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(23, 0);
    private static final int ANTECEDENCIA_DIAS = 30;

    private final DataSource ds;
    private final Clock relogio;
    private final ReservaValidator validator = new ReservaValidator();

    public ReservaServiceImpl(DataSource ds) {
        this(ds, Clock.system(ZONA));
    }

    public ReservaServiceImpl(DataSource ds, Clock relogio) {
        this.ds = ds;
        this.relogio = relogio;
    }

    /**
     * J05: cria uma reserva de forma atômica. O laboratório é travado com FOR UPDATE,
     * as regras e o conflito são verificados e a inserção acontece na mesma transação.
     */
    @Override
    public Reserva reservar(UsuarioSessao usuario, Reserva r) {
        validarFormato(r);
        return Transacao.executar(ds, con -> {
            bloquearLaboratorio(con, r.getLaboratorioId());
            verificarRegras(con, usuario, r);
            ReservaDAO dao = new ReservaDAO(con);
            if (dao.existeConflito(r.getLaboratorioId(), r.getData(), r.getHoraInicio(), r.getHoraFim(), 0L))
                throw new ConflitoHorarioException("Horário já reservado para este laboratório.");
            Perfil perfil = usuario.getPerfil();
            if (perfil.temLimiteDeReservasFuturas()
                    && dao.contarFuturasAtivas(usuario.getId(), hoje()) >= perfil.limiteReservasFuturas())
                throw new RegraViolada("O seu perfil permite no máximo " + perfil.limiteReservasFuturas() + " reservas futuras ativas.");
            r.setUsuarioId(usuario.getId());
            r.setStatus(usuario.getPerfil().statusInicialDaReserva());
            r.setGrupoRecorrencia(null);
            return dao.inserir(r);
        });
    }

    /**
     * J06: reserva recorrente, a mesma faixa toda semana por 2 a 8 semanas. É tudo ou nada:
     * todas as ocorrências são verificadas antes de qualquer inserção, e se alguma falhar
     * nenhuma é gravada e a exceção lista as datas que falharam.
     */
    @Override
    public List<Reserva> reservarRecorrente(UsuarioSessao usuario, Reserva modelo, int semanas) {
        if (!usuario.getPerfil().podeReservarRecorrente())
            throw new AcessoNegadoException("Somente professores e administradores criam reservas recorrentes.");
        if (semanas < 2 || semanas > 8)
            throw new DadosInvalidosException("A recorrência deve ter de 2 a 8 semanas.");
        validarFormato(modelo);

        String grupo = UUID.randomUUID().toString();
        return Transacao.executar(ds, con -> {
            bloquearLaboratorio(con, modelo.getLaboratorioId());
            ReservaDAO dao = new ReservaDAO(con);

            List<Reserva> ocorrencias = new ArrayList<>();
            List<String> falhas = new ArrayList<>();
            boolean houveConflito = false;
            for (int i = 0; i < semanas; i++) {
                Reserva r = copiar(modelo, modelo.getData().plusWeeks(i));
                try {
                    verificarRegras(con, usuario, r);
                    if (dao.existeConflito(r.getLaboratorioId(), r.getData(), r.getHoraInicio(), r.getHoraFim(), 0L)) {
                        houveConflito = true;
                        falhas.add(r.getData() + " (horário já reservado)");
                    } else {
                        ocorrencias.add(r);
                    }
                } catch (NaoEncontradoException e) {
                    throw e;
                } catch (LabReservaException e) {
                    falhas.add(r.getData() + " (" + e.getMessage() + ")");
                }
            }

            if (!falhas.isEmpty()) {
                String msg = "Nenhuma reserva foi criada. Datas com falha: " + String.join("; ", falhas);
                throw houveConflito ? new ConflitoHorarioException(msg) : new RegraViolada(msg);
            }

            for (Reserva r : ocorrencias) {
                r.setUsuarioId(usuario.getId());
                r.setStatus(usuario.getPerfil().statusInicialDaReserva());
                r.setGrupoRecorrencia(grupo);
                dao.inserir(r);
            }
            return ocorrencias;
        });
    }

    /**
     * J07 e regra 7: aprova uma pendente. Na mesma transação, trava o laboratório,
     * relê a reserva, verifica de novo os conflitos e só então altera o status.
     */
    @Override
    public void aprovar(UsuarioSessao usuario, long id) {
        exigirAdmin(usuario);
        Transacao.atualizar(ds, con -> {
            ReservaDAO dao = new ReservaDAO(con);
            Reserva inicial = dao.buscarPorId(id)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));
            bloquearLaboratorio(con, inicial.getLaboratorioId());

            // Relê depois do lock: outro administrador pode ter mudado o status enquanto esperávamos.
            Reserva atual = dao.buscarPorId(id)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));
            if (atual.getStatus() != StatusReserva.PENDENTE)
                throw new RegraViolada("Só reservas pendentes podem ser aprovadas.");

            boolean conflitaComConfirmada = dao.sobrepostas(atual.getLaboratorioId(), atual.getData(),
                            atual.getHoraInicio(), atual.getHoraFim(), id).stream()
                    .anyMatch(o -> o.getStatus() == StatusReserva.CONFIRMADA);
            if (conflitaComConfirmada)
                throw new ConflitoHorarioException("Não é possível aprovar: a faixa já está confirmada para outra reserva.");

            dao.atualizarStatus(id, StatusReserva.CONFIRMADA);
        });
    }

    /**
     * Regra 6: o dono cancela até 1 hora antes do início; depois disso, só o ADMIN,
     * que pode cancelar qualquer reserva a qualquer momento. A cancelada libera a faixa.
     */
    @Override
    public void cancelar(UsuarioSessao usuario, long id) {
        Transacao.atualizar(ds, con -> {
            ReservaDAO dao = new ReservaDAO(con);
            Reserva r = dao.buscarPorId(id)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));

            boolean admin = usuario.getPerfil().podeCancelarQualquerReserva();
            if (!admin && !r.getUsuarioId().equals(usuario.getId()))
                throw new AcessoNegadoException("Você só pode cancelar as suas reservas.");
            if (!r.getStatus().estaAtiva())
                throw new RegraViolada("Só reservas pendentes ou confirmadas podem ser canceladas.");
            if (!admin && !r.dentroDoPrazoDeCancelamento(LocalDateTime.now(relogio)))
                throw new RegraViolada("O cancelamento é permitido até 1 hora antes do início. Procure o administrador.");
            dao.atualizarStatus(id, StatusReserva.CANCELADA);
        });
    }

    /** Regra 7: o ADMIN recusa uma pendente. */
    @Override
    public void recusar(UsuarioSessao usuario, long id) {
        exigirAdmin(usuario);
        Transacao.atualizar(ds, con -> {
            ReservaDAO dao = new ReservaDAO(con);
            Reserva r = dao.buscarPorId(id)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));
            if (r.getStatus() != StatusReserva.PENDENTE)
                throw new RegraViolada("Só reservas pendentes podem ser recusadas.");
            dao.atualizarStatus(id, StatusReserva.RECUSADA);
        });
    }

    // ---------- Consultas ----------

    @Override
    public List<Reserva> agenda(long laboratorioId, LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio))
            throw new DadosInvalidosException("Intervalo de datas inválido.");
        return Transacao.executar(ds, con -> {
            if (new LaboratorioDAO(con).buscarPorId(laboratorioId).isEmpty())
                throw new NaoEncontradoException("Laboratório não encontrado.");
            return new ReservaDAO(con).agenda(laboratorioId, inicio, fim);
        });
    }

    @Override
    public AgendaPublicaDTO agendaPublica(String codigoLaboratorio, LocalDate data) {
        String codigo = codigoLaboratorio == null ? "" : codigoLaboratorio.trim().toUpperCase();
        LocalDate segunda = data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return Transacao.executar(ds, con -> {
            Laboratorio lab = new LaboratorioDAO(con).buscarPorCodigo(codigo)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório " + codigo + " não encontrado."));
            List<Reserva> ocupadas = new ReservaDAO(con).agenda(lab.getId(), segunda, segunda.plusDays(4));
            return Montador.agendaPublica(lab, segunda, ocupadas);   // D04: conversão no montador
        });
    }

    @Override
    public List<Reserva> minhasReservas(UsuarioSessao usuario) {
        return Transacao.executar(ds, con -> new ReservaDAO(con).doUsuario(usuario.getId()));
    }

    @Override
    public List<Reserva> pendentes(UsuarioSessao usuario) {
        exigirAdmin(usuario);
        return Transacao.executar(ds, con -> new ReservaDAO(con).pendentes());
    }

    @Override
    public List<Reserva> listar(UsuarioSessao usuario, StatusReserva status, Long laboratorioId) {
        if (!usuario.getPerfil().isAdministrador())
            return minhasReservas(usuario);
        return Transacao.executar(ds, con -> new ReservaDAO(con).listar(status, laboratorioId));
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
        int limite = u.getPerfil().limiteHorasPorReserva();
        if (horas > limite)
            throw new RegraViolada("O limite para o seu perfil é de " + limite + " h por reserva.");
    }

    private void validarFormato(Reserva r) {
        List<String> erros = validator.validar(r);
        if (!erros.isEmpty())
            throw new DadosInvalidosException(String.join(" ", erros));
    }

    private LocalDate hoje() {
        return LocalDate.now(relogio);
    }


    private static Reserva copiar(Reserva base, LocalDate data) {
        Reserva r = new Reserva();
        r.setLaboratorioId(base.getLaboratorioId());
        r.setData(data);
        r.setHoraInicio(base.getHoraInicio());
        r.setHoraFim(base.getHoraFim());
        r.setParticipantes(base.getParticipantes());
        r.setFinalidade(base.getFinalidade());
        return r;
    }

    private static void exigirAdmin(UsuarioSessao u) {
        if (u == null || !u.getPerfil().isAdministrador())
            throw new AcessoNegadoException("Apenas administradores podem executar esta operação.");
    }
}
