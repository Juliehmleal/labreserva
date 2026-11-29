package br.edu.ifsp.labreserva.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * D03: saída de GET /api/publico/agenda. É um filtro de saída: só as faixas ocupadas da
 * semana, sem nome, e-mail, finalidade ou id de quem reservou.
 */
public class AgendaPublicaDTO {

    public String laboratorio;
    public String nomeLaboratorio;
    public String semanaInicio;
    public String semanaFim;
    public List<FaixaOcupadaDTO> faixasOcupadas = new ArrayList<>();

    public static class FaixaOcupadaDTO {
        public String data;
        public String inicio;
        public String fim;

        public FaixaOcupadaDTO(String data, String inicio, String fim) {
            this.data = data;
            this.inicio = inicio;
            this.fim = fim;
        }
    }
}
