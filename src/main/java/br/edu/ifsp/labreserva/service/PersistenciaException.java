package br.edu.ifsp.labreserva.service;

public class PersistenciaException extends LabReservaException {
    public PersistenciaException(String mensagem, Throwable causa) { super(mensagem, causa); }
}