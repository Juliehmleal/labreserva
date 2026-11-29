package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Reserva;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de exibição da agenda: grade dias (segunda a sexta) × horas (07:00 às 23:00).
 * Só organiza para a JSP as reservas que o serviço devolveu; não decide regras.
 */
public class GradeSemana {

    public static final int PRIMEIRA_HORA = 7;
    public static final int ULTIMA_HORA = 22; // última faixa: 22:00 às 23:00

    private final LocalDate segunda;
    private final List<LocalDate> dias = new ArrayList<>();
    private final List<Linha> linhas = new ArrayList<>();

    public GradeSemana(LocalDate qualquerDia, List<Reserva> reservas) {
        this.segunda = inicioDaSemana(qualquerDia);
        for (int d = 0; d < 5; d++) dias.add(segunda.plusDays(d));
        for (int h = PRIMEIRA_HORA; h <= ULTIMA_HORA; h++) {
            Linha linha = new Linha(h);
            for (LocalDate dia : dias) linha.celulas.add(new Celula(dia, h, ocupante(reservas, dia, h)));
            linhas.add(linha);
        }
    }

    /** Segunda-feira da semana do dia; no sábado e no domingo, a semana seguinte (a atual já acabou). */
    public static LocalDate inicioDaSemana(LocalDate dia) {
        DayOfWeek d = dia.getDayOfWeek();
        if (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY)
            return dia.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        return dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static Reserva ocupante(List<Reserva> reservas, LocalDate dia, int hora) {
        LocalTime inicio = LocalTime.of(hora, 0);
        LocalTime fim = inicio.plusHours(1);
        for (Reserva r : reservas) {
            if (r.getData().equals(dia) && r.getHoraInicio().isBefore(fim) && r.getHoraFim().isAfter(inicio))
                return r;
        }
        return null;
    }

    public LocalDate getSegunda() { return segunda; }
    public LocalDate getSexta() { return segunda.plusDays(4); }
    public LocalDate getSemanaAnterior() { return segunda.minusWeeks(1); }
    public LocalDate getProximaSemana() { return segunda.plusWeeks(1); }
    public List<LocalDate> getDias() { return dias; }

    /** Cabeçalhos das colunas, por exemplo "seg 07/12". */
    public List<String> getRotulosDias() {
        String[] nomes = {"seg", "ter", "qua", "qui", "sex"};
        List<String> rotulos = new ArrayList<>();
        for (int i = 0; i < dias.size(); i++)
            rotulos.add(String.format("%s %02d/%02d", nomes[i], dias.get(i).getDayOfMonth(), dias.get(i).getMonthValue()));
        return rotulos;
    }
    public List<Linha> getLinhas() { return linhas; }

    public static class Linha {
        private final int hora;
        private final List<Celula> celulas = new ArrayList<>();

        Linha(int hora) { this.hora = hora; }

        public String getFaixa() { return String.format("%02d:00–%02d:00", hora, hora + 1); }
        public List<Celula> getCelulas() { return celulas; }
    }

    public static class Celula {
        private final LocalDate data;
        private final int hora;
        private final Reserva reserva;

        Celula(LocalDate data, int hora, Reserva reserva) {
            this.data = data;
            this.hora = hora;
            this.reserva = reserva;
        }

        public boolean isLivre() { return reserva == null; }
        public String getStatus() { return reserva == null ? "livre" : reserva.getStatus().name(); }
        public Reserva getReserva() { return reserva; }
        public LocalDate getData() { return data; }
        public String getInicio() { return String.format("%02d:00", hora); }
        public String getFim() { return String.format("%02d:00", hora + 1); }
    }
}
