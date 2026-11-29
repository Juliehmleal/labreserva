package br.edu.ifsp.labreserva.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * D02: visão agregada do dashboard num único DTO, usado pela página /admin/dashboard
 * e por GET /api/dashboard. Os números vêm de consultas com GROUP BY no banco.
 */
public class DashboardDTO {

    public String semanaInicio;
    public String semanaFim;

    /** Ocupação da semana por laboratório ativo, em % das 80 h disponíveis (5 dias × 16 h). */
    public List<OcupacaoDTO> ocupacaoSemana = new ArrayList<>();

    /** Quantidade de reservas por status (todos os status aparecem, mesmo com zero). */
    public Map<String, Integer> reservasPorStatus = new LinkedHashMap<>();

    /** Os 3 laboratórios mais usados (horas confirmadas). */
    public List<LaboratorioUsoDTO> laboratoriosMaisUsados = new ArrayList<>();

    /** Faixa de horário com mais reservas ativas, por exemplo "10:00–11:00"; null se não houver. */
    public HorarioPicoDTO horarioMaiorProcura;

    public int usuariosOnline;

    // Getters para a JSP (EL lê propriedades por getXxx). A API serializa os campos.
    public String getSemanaInicio() { return semanaInicio; }
    public String getSemanaFim() { return semanaFim; }
    public List<OcupacaoDTO> getOcupacaoSemana() { return ocupacaoSemana; }
    public Map<String, Integer> getReservasPorStatus() { return reservasPorStatus; }
    public List<LaboratorioUsoDTO> getLaboratoriosMaisUsados() { return laboratoriosMaisUsados; }
    public HorarioPicoDTO getHorarioMaiorProcura() { return horarioMaiorProcura; }
    public int getUsuariosOnline() { return usuariosOnline; }

    public static class OcupacaoDTO {
        public String codigo;
        public String nome;
        public double horasReservadas;
        public double percentual;

        public String getCodigo() { return codigo; }
        public String getNome() { return nome; }
        public double getHorasReservadas() { return horasReservadas; }
        public double getPercentual() { return percentual; }
    }

    public static class LaboratorioUsoDTO {
        public String codigo;
        public String nome;
        public int reservas;
        public double horas;

        public String getCodigo() { return codigo; }
        public String getNome() { return nome; }
        public int getReservas() { return reservas; }
        public double getHoras() { return horas; }
    }

    public static class HorarioPicoDTO {
        public String faixa;
        public int reservas;

        public String getFaixa() { return faixa; }
        public int getReservas() { return reservas; }
    }
}
