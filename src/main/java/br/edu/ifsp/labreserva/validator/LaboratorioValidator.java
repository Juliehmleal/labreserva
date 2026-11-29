package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Laboratorio;

import java.util.ArrayList;
import java.util.List;

public class LaboratorioValidator {

    public List<String> validar(Laboratorio l) {
        List<String> erros = new ArrayList<>();

        String codigo = l.getCodigo() == null ? "" : l.getCodigo().trim();
        if (!codigo.matches("[A-Z0-9]{3,20}"))
            erros.add("O código deve ter de 3 a 20 letras maiúsculas ou números (ex.: LAB01).");

        String nome = l.getNome() == null ? "" : l.getNome().trim();
        if (nome.length() < 3 || nome.length() > 100)
            erros.add("O nome deve ter de 3 a 100 caracteres.");

        if (l.getCapacidade() < 1) erros.add("A capacidade deve ser de pelo menos 1.");

        if (l.getRecursos() != null && l.getRecursos().length() > 255)
            erros.add("Os recursos devem ter no máximo 255 caracteres.");

        return erros;
    }
}