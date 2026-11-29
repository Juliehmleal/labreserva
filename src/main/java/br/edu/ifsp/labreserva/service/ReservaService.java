package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.AgendaPublicaDTO;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.time.LocalDate;
import java.util.List;

/**
 * L01: contrato das operações de reserva. Toda operação recebe o usuário autenticado
 * como parâmetro (L03) e lança exceções da aplicação quando uma regra é violada (L04).
 */
public interface ReservaService {

    Reserva reservar(UsuarioSessao usuario, Reserva reserva);

    /** Mesma faixa toda semana, por 2 a 8 semanas. Tudo ou nada. */
    List<Reserva> reservarRecorrente(UsuarioSessao usuario, Reserva modelo, int semanas);

    void cancelar(UsuarioSessao usuario, long reservaId);

    void aprovar(UsuarioSessao usuario, long reservaId);

    void recusar(UsuarioSessao usuario, long reservaId);

    /** Reservas ativas do laboratório entre as datas (inclusive). */
    List<Reserva> agenda(long laboratorioId, LocalDate inicio, LocalDate fim);

    /**
     * D03: agenda pública da semana que contém a data, sem login. Devolve só as faixas
     * ocupadas, já como DTO, sem dados de quem reservou. Laboratório inexistente: 404.
     */
    AgendaPublicaDTO agendaPublica(String codigoLaboratorio, LocalDate data);

    List<Reserva> minhasReservas(UsuarioSessao usuario);

    /** Somente ADMIN. */
    List<Reserva> pendentes(UsuarioSessao usuario);

    /** ADMIN vê todas, com filtros opcionais; os demais perfis veem só as suas. */
    List<Reserva> listar(UsuarioSessao usuario, StatusReserva status, Long laboratorioId);
}
