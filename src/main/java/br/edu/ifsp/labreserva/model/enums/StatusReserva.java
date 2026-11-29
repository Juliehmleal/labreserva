package br.edu.ifsp.labreserva.model.enums;

public enum StatusReserva {
    PENDENTE, CONFIRMADA, RECUSADA, CANCELADA;

    public boolean estaAtiva() {
        return this == PENDENTE || this == CONFIRMADA;
    }
}