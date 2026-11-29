package br.edu.ifsp.labreserva.model.enums;

/**
 * L02: as regras que dependem do perfil ficam no domínio, num só lugar.
 * O ReservaService consulta o perfil em vez de espalhar "if (perfil == ...)".
 */
public enum Perfil {

    /** Reserva nasce PENDENTE, até 2 h, no máximo 2 reservas futuras ativas. */
    ALUNO(StatusReserva.PENDENTE, 2, 2, false, false),

    /** Reserva nasce CONFIRMADA, até 4 h, pode criar reserva recorrente. */
    PROFESSOR(StatusReserva.CONFIRMADA, 4, Integer.MAX_VALUE, true, false),

    /** Tudo do professor, mais aprovar, recusar, gerenciar laboratórios e cancelar qualquer reserva. */
    ADMIN(StatusReserva.CONFIRMADA, 4, Integer.MAX_VALUE, true, true);

    private final StatusReserva statusInicial;
    private final int limiteHorasPorReserva;
    private final int limiteReservasFuturas;
    private final boolean podeReservarRecorrente;
    private final boolean administrador;

    Perfil(StatusReserva statusInicial, int limiteHorasPorReserva, int limiteReservasFuturas,
           boolean podeReservarRecorrente, boolean administrador) {
        this.statusInicial = statusInicial;
        this.limiteHorasPorReserva = limiteHorasPorReserva;
        this.limiteReservasFuturas = limiteReservasFuturas;
        this.podeReservarRecorrente = podeReservarRecorrente;
        this.administrador = administrador;
    }

    public StatusReserva statusInicialDaReserva() { return statusInicial; }
    public int limiteHorasPorReserva() { return limiteHorasPorReserva; }
    public boolean temLimiteDeReservasFuturas() { return limiteReservasFuturas != Integer.MAX_VALUE; }
    public int limiteReservasFuturas() { return limiteReservasFuturas; }
    public boolean podeReservarRecorrente() { return podeReservarRecorrente; }
    public boolean isAdministrador() { return administrador; }

    /** ADMIN cancela qualquer reserva a qualquer momento; os demais só as suas, até 1 h antes. */
    public boolean podeCancelarQualquerReserva() { return administrador; }
}
