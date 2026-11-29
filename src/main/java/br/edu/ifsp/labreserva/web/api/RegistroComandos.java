package br.edu.ifsp.labreserva.web.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * W05: tabela de rotas da API. Cada entrada liga "MÉTODO /caminho/{param}" a um Command.
 * O roteamento é genérico: um endpoint novo é só mais uma chamada a registrar(...).
 */
public class RegistroComandos {

    private final List<Rota> rotas = new ArrayList<>();

    public RegistroComandos registrar(String metodo, String padrao, Comando comando) {
        rotas.add(new Rota(metodo.toUpperCase(), padrao, comando));
        return this;
    }

    /** Procura a rota do método e caminho; devolve o Command e os parâmetros {x} extraídos. */
    public Optional<Encontrada> procurar(String metodo, String caminho) {
        for (Rota r : rotas) {
            if (!r.metodo.equals(metodo)) continue;
            Matcher m = r.regex.matcher(caminho);
            if (m.matches()) {
                Map<String, String> params = new HashMap<>();
                for (int i = 0; i < r.nomes.size(); i++) params.put(r.nomes.get(i), m.group(i + 1));
                return Optional.of(new Encontrada(r.comando, params));
            }
        }
        return Optional.empty();
    }

    /** O caminho existe com outro método? Usado para responder 405 em vez de 404. */
    public boolean existeCaminho(String caminho) {
        return rotas.stream().anyMatch(r -> r.regex.matcher(caminho).matches());
    }

    public record Encontrada(Comando comando, Map<String, String> parametros) {}

    private static final class Rota {
        private static final Pattern PARAMETRO = Pattern.compile("\\{([a-zA-Z]+)}");

        final String metodo;
        final Pattern regex;
        final List<String> nomes = new ArrayList<>();
        final Comando comando;

        Rota(String metodo, String padrao, Comando comando) {
            this.metodo = metodo;
            this.comando = comando;
            Matcher m = PARAMETRO.matcher(padrao);
            StringBuilder sb = new StringBuilder();
            int fim = 0;
            while (m.find()) {
                sb.append(Pattern.quote(padrao.substring(fim, m.start()))).append("([^/]+)");
                nomes.add(m.group(1));
                fim = m.end();
            }
            sb.append(Pattern.quote(padrao.substring(fim)));
            this.regex = Pattern.compile(sb.toString());
        }
    }
}
