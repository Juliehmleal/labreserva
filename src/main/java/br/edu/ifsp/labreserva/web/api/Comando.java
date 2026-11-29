package br.edu.ifsp.labreserva.web.api;

import java.io.IOException;

/**
 * W05: um Command por endpoint da API. Ele só traduz a entrada (JSON, parâmetros) em uma
 * chamada de serviço e a saída em JSON; regras de negócio ficam no serviço (L02).
 */
@FunctionalInterface
public interface Comando {

    void executar(ContextoApi ctx) throws IOException;
}
