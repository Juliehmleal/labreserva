package br.edu.ifsp.labreserva.service;

public class NaoAutenticadoException extends LabReservaException {
    public NaoAutenticadoException(String mensagem) { super(mensagem); }
}