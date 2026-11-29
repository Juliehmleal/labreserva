package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;

import java.time.LocalDate;

/** L01 / D02: contrato do dashboard administrativo. */
public interface DashboardService {

    /**
     * Monta o dashboard da semana que contém o dia informado. Somente ADMIN.
     * A contagem de usuários on-line vem da web (listener de sessão), por isso é parâmetro:
     * o serviço não conhece a API de servlets (L03).
     */
    DashboardDTO montar(UsuarioSessao usuario, LocalDate diaDaSemana, int usuariosOnline);
}
