package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Reserva;

import java.util.ArrayList;
import java.util.List;

public class ReservaValidator {

    public List<String> validar(Reserva r) {
        List<String> erros = new ArrayList<>();

        if (r.getLaboratorioId() == null) erros.add("Selecione um laboratório.");
        if (r.getData() == null) erros.add("Informe a data.");

        if (r.getHoraInicio() == null || r.getHoraFim() == null) {
            erros.add("Informe o horário de início e de fim.");
        } else {
            if (r.getHoraInicio().getMinute() != 0 || r.getHoraFim().getMinute() != 0)
                erros.add("Início e fim devem ser em horas cheias.");
            if (!r.getHoraFim().isAfter(r.getHoraInicio()))
                erros.add("O horário de fim deve ser depois do início.");
        }

        if (r.getParticipantes() < 1) erros.add("Informe pelo menos 1 participante.");

        String finalidade = r.getFinalidade() == null ? "" : r.getFinalidade().trim();
        if (finalidade.length() < 5 || finalidade.length() > 200)
            erros.add("A finalidade deve ter de 5 a 200 caracteres.");

        return erros;
    }
}