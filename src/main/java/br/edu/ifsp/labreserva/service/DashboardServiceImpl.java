package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import javax.sql.DataSource;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;

/** D02: monta o DashboardDTO a partir das consultas agregadas do ReservaDAO, numa só transação. */
public class DashboardServiceImpl implements DashboardService {

    /** Segunda a sexta, das 07:00 às 23:00: 5 × 16 = 80 horas por semana e laboratório. */
    static final int HORAS_SEMANA = 5 * 16;

    private final DataSource ds;

    public DashboardServiceImpl(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public DashboardDTO montar(UsuarioSessao usuario, LocalDate diaDaSemana, int usuariosOnline) {
        if (usuario == null || !usuario.getPerfil().isAdministrador())
            throw new AcessoNegadoException("Apenas administradores veem o dashboard.");

        // No sábado e no domingo a semana útil já acabou: o dashboard mostra a seguinte.
        DayOfWeek diaSemana = diaDaSemana.getDayOfWeek();
        LocalDate segunda = (diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY)
                ? diaDaSemana.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                : diaDaSemana.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sexta = segunda.plusDays(4);

        return Transacao.executar(ds, con -> {
            ReservaDAO dao = new ReservaDAO(con);
            DashboardDTO d = new DashboardDTO();
            d.semanaInicio = segunda.toString();
            d.semanaFim = sexta.toString();
            d.ocupacaoSemana = dao.ocupacaoPorLaboratorio(segunda, sexta, HORAS_SEMANA);

            Map<String, Integer> porStatus = dao.contarPorStatus();
            for (StatusReserva s : StatusReserva.values())
                d.reservasPorStatus.put(s.name(), porStatus.getOrDefault(s.name(), 0));

            d.laboratoriosMaisUsados = dao.maisUsados(3);
            d.horarioMaiorProcura = dao.horarioMaiorProcura();
            d.usuariosOnline = usuariosOnline;
            return d;
        });
    }
}
