package br.edu.ifsp.labreserva.model;

import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Reserva {
    private Long id;
    private Long laboratorioId;
    private Long usuarioId;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int participantes;
    private String finalidade;
    private StatusReserva status;
    private LocalDateTime criadaEm;
    private String grupoRecorrencia;

    private String codigoLaboratorio;
    private String nomeUsuario;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getLaboratorioId() {
        return laboratorioId;
    }

    public void setLaboratorioId(Long laboratorioId) {
        this.laboratorioId = laboratorioId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }

    public int getParticipantes() {
        return participantes;
    }

    public void setParticipantes(int participantes) {
        this.participantes = participantes;
    }

    public String getFinalidade() {
        return finalidade;
    }

    public void setFinalidade(String finalidade) {
        this.finalidade = finalidade;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public void setCriadaEm(LocalDateTime criadaEm) {
        this.criadaEm = criadaEm;
    }

    public String getGrupoRecorrencia() {
        return grupoRecorrencia;
    }

    public void setGrupoRecorrencia(String grupoRecorrencia) {
        this.grupoRecorrencia = grupoRecorrencia;
    }

    public String getCodigoLaboratorio() {
        return codigoLaboratorio;
    }

    public void setCodigoLaboratorio(String codigoLaboratorio) {
        this.codigoLaboratorio = codigoLaboratorio;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    // ---------- Regra 6 (cancelamento), no domínio para servir ao serviço e às páginas ----------

    /** O dono pode cancelar até 1 hora antes do início. */
    public boolean dentroDoPrazoDeCancelamento(LocalDateTime agora) {
        return agora.isBefore(data.atTime(horaInicio).minusHours(1));
    }

    /** Ativa e, para quem não é ADMIN, do próprio usuário e dentro do prazo. */
    public boolean podeSerCanceladaPor(Perfil perfil, Long idUsuario, LocalDateTime agora) {
        if (status == null || !status.estaAtiva()) return false;
        if (perfil.podeCancelarQualquerReserva()) return true;
        return usuarioId != null && usuarioId.equals(idUsuario) && dentroDoPrazoDeCancelamento(agora);
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }
}