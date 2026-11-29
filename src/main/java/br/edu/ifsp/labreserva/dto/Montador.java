package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * D04: único ponto de conversão entre entidades e DTOs. Commands e JSPs não montam DTOs
 * nem leem campos de entidade para isso: chamam este montador (ou recebem do serviço
 * um DTO já pronto, como o dashboard e a agenda pública).
 */
public final class Montador {

    private Montador() {}

    // ---------- entidade -> DTO ----------

    public static LaboratorioDTO paraDTO(Laboratorio l) {
        LaboratorioDTO d = new LaboratorioDTO();
        d.id = l.getId();
        d.codigo = l.getCodigo();
        d.nome = l.getNome();
        d.capacidade = l.getCapacidade();
        d.recursos = l.getRecursos();
        d.ativo = l.isAtivo();
        return d;
    }

    public static ReservaDTO paraDTO(Reserva r) {
        ReservaDTO d = new ReservaDTO();
        d.id = r.getId();
        d.laboratorioId = r.getLaboratorioId();
        d.laboratorioCodigo = r.getCodigoLaboratorio();
        d.usuarioId = r.getUsuarioId();
        d.usuarioNome = r.getNomeUsuario();
        d.data = r.getData().toString();
        d.horaInicio = r.getHoraInicio().toString();
        d.horaFim = r.getHoraFim().toString();
        d.participantes = r.getParticipantes();
        d.finalidade = r.getFinalidade();
        d.status = r.getStatus() == null ? null : r.getStatus().name();
        d.criadaEm = r.getCriadaEm() == null ? null : r.getCriadaEm().toString();
        d.grupoRecorrencia = r.getGrupoRecorrencia();
        return d;
    }

    public static List<LaboratorioDTO> laboratorios(List<Laboratorio> lista) {
        return lista.stream().map(Montador::paraDTO).toList();
    }

    public static List<ReservaDTO> reservas(List<Reserva> lista) {
        return lista.stream().map(Montador::paraDTO).toList();
    }

    /** D03: só as faixas (data, início e fim); nada de quem reservou nem para quê. */
    public static AgendaPublicaDTO agendaPublica(Laboratorio lab, LocalDate segunda, List<Reserva> reservas) {
        AgendaPublicaDTO d = new AgendaPublicaDTO();
        d.laboratorio = lab.getCodigo();
        d.nomeLaboratorio = lab.getNome();
        d.semanaInicio = segunda.toString();
        d.semanaFim = segunda.plusDays(4).toString();
        for (Reserva r : reservas)
            d.faixasOcupadas.add(new AgendaPublicaDTO.FaixaOcupadaDTO(
                    r.getData().toString(), r.getHoraInicio().toString(), r.getHoraFim().toString()));
        return d;
    }

    // ---------- DTO -> entidade ----------

    public static Laboratorio paraEntidade(LaboratorioDTO d) {
        Laboratorio l = new Laboratorio();
        l.setId(d.id);
        l.setCodigo(d.codigo);
        l.setNome(d.nome);
        l.setCapacidade(d.capacidade == null ? 0 : d.capacidade);
        l.setRecursos(d.recursos);
        l.setAtivo(d.ativo == null || d.ativo);
        return l;
    }

    /** Datas e horas em formato errado são dados inválidos (400). */
    public static Reserva paraEntidade(ReservaEntradaDTO d) {
        Reserva r = new Reserva();
        r.setLaboratorioId(d.laboratorioId);
        r.setData(data(d.data, "data"));
        r.setHoraInicio(hora(d.horaInicio, "horaInicio"));
        r.setHoraFim(hora(d.horaFim, "horaFim"));
        r.setParticipantes(d.participantes == null ? 0 : d.participantes);
        r.setFinalidade(d.finalidade);
        return r;
    }

    public static LocalDate data(String valor, String campo) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            throw new DadosInvalidosException("Campo " + campo + " deve estar no formato AAAA-MM-DD.");
        }
    }

    private static LocalTime hora(String valor, String campo) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return LocalTime.parse(valor.trim());
        } catch (DateTimeParseException e) {
            throw new DadosInvalidosException("Campo " + campo + " deve estar no formato HH:mm.");
        }
    }
}
