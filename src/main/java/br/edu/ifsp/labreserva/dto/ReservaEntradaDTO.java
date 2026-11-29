package br.edu.ifsp.labreserva.dto;

/**
 * D01: entrada de POST /api/reservas e /api/reservas/recorrentes.
 * Datas e horas chegam como texto (data "AAAA-MM-DD", horas "HH:mm"); o usuário vem da sessão,
 * nunca do corpo. semanas só é usado na recorrência.
 */
public class ReservaEntradaDTO {
    public Long laboratorioId;
    public String data;
    public String horaInicio;
    public String horaFim;
    public Integer participantes;
    public String finalidade;
    public Integer semanas;
}
