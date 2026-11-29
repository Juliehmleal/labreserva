package br.edu.ifsp.labreserva.web;

import br.edu.ifsp.labreserva.service.AcessoNegadoException;
import br.edu.ifsp.labreserva.service.ConflitoHorarioException;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.NaoAutenticadoException;
import br.edu.ifsp.labreserva.service.NaoEncontradoException;
import br.edu.ifsp.labreserva.service.RegraViolada;

/**
 * L04: tradução das exceções da aplicação para códigos HTTP, num só lugar.
 * Usado pela API (resposta JSON) e pelas páginas (página de erro ou mensagem no formulário).
 */
public final class StatusHttp {

    private StatusHttp() {}

    public static int de(Throwable e) {
        if (e instanceof DadosInvalidosException) return 400;   // dados inválidos
        if (e instanceof NaoAutenticadoException) return 401;   // sem login ou credenciais erradas
        if (e instanceof AcessoNegadoException) return 403;     // perfil sem permissão
        if (e instanceof NaoEncontradoException) return 404;    // recurso inexistente
        if (e instanceof ConflitoHorarioException) return 409;  // conflito de horário
        if (e instanceof RegraViolada) return 422;              // regra de negócio violada
        return 500;
    }
}
