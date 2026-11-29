package br.edu.ifsp.labreserva.dto;

/**
 * D01: saída de reserva na API (usuário logado vendo as suas, ou ADMIN vendo todas).
 * Do usuário só vão id e nome: nenhum DTO expõe e-mail ou senha.
 */
public class ReservaDTO {
    public Long id;
    public Long laboratorioId;
    public String laboratorioCodigo;
    public Long usuarioId;
    public String usuarioNome;
    public String data;
    public String horaInicio;
    public String horaFim;
    public int participantes;
    public String finalidade;
    public String status;
    public String criadaEm;
    public String grupoRecorrencia;
}
