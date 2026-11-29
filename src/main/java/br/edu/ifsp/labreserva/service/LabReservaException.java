package br.edu.ifsp.labreserva.service;

public class LabReservaException extends RuntimeException {
    public LabReservaException(String mensagem) { super(mensagem); }
    public LabReservaException(String mensagem, Throwable causa) { super(mensagem, causa); }
}