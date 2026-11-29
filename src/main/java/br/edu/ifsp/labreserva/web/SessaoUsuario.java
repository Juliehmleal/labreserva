package br.edu.ifsp.labreserva.web;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.web.page.PaginaBase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * S02: início e fim da sessão do usuário, usados pela página de login e pela API.
 */
public final class SessaoUsuario {

    private SessaoUsuario() {}

    /**
     * Depois do login o identificador da sessão muda: a sessão anterior (se houver) é
     * invalidada e uma nova é criada. Isso impede a fixação de sessão (alguém que conhecia
     * o id antigo não herda o login). A sessão guarda só o UsuarioSessao (S03).
     */
    public static void iniciar(HttpServletRequest req, UsuarioSessao usuario) {
        HttpSession antiga = req.getSession(false);
        if (antiga != null) antiga.invalidate();
        HttpSession nova = req.getSession(true);
        nova.setAttribute(PaginaBase.ATRIBUTO_USUARIO, usuario);
    }

    /** Logout: invalida a sessão inteira, e não só remove o usuário. */
    public static void encerrar(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao != null) sessao.invalidate();
    }
}
