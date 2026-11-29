package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * W03: mensagem de confirmação do Post/Redirect/Get. O POST guarda a mensagem na sessão
 * antes do redirect; o GET seguinte a move para a requisição e a apaga da sessão,
 * então ela aparece uma única vez (um F5 na página não repete a mensagem).
 */
public final class Flash {

    private static final String SUCESSO = "flash";
    private static final String ERRO = "flashErro";

    private Flash() {}

    public static void sucesso(HttpServletRequest req, String mensagem) {
        guardar(req, SUCESSO, mensagem);
    }

    public static void erro(HttpServletRequest req, String mensagem) {
        guardar(req, ERRO, mensagem);
    }

    /** Chamado antes de exibir qualquer página: lê e remove as mensagens pendentes. */
    public static void consumir(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao == null) return;
        for (String chave : new String[]{SUCESSO, ERRO}) {
            Object msg = sessao.getAttribute(chave);
            if (msg != null) {
                req.setAttribute(chave, msg);
                sessao.removeAttribute(chave);
            }
        }
    }

    private static void guardar(HttpServletRequest req, String chave, String mensagem) {
        HttpSession sessao = req.getSession(false);
        if (sessao != null) sessao.setAttribute(chave, mensagem);
    }
}
