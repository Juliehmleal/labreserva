package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.web.api.FrontController;
import br.edu.ifsp.labreserva.web.page.PaginaBase;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * F02: sem usuário na sessão, as páginas redirecionam para /login e a API responde 401 em JSON.
 * Usa getSession(false): o filtro nunca cria sessão. Login, recursos estáticos e a API
 * pública ficam liberados.
 */
public class FiltroAutenticacao implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String caminho = caminho(req);

        if (liberado(caminho)) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession sessao = req.getSession(false);
        Object usuario = sessao == null ? null : sessao.getAttribute(PaginaBase.ATRIBUTO_USUARIO);
        if (usuario != null) {
            chain.doFilter(req, resp);
            return;
        }

        if (ehApi(caminho)) {
            FrontController.erro(req, resp, HttpServletResponse.SC_UNAUTHORIZED, "Não autenticado. Faça login em /api/auth/login.");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }

    static String caminho(HttpServletRequest req) {
        return req.getRequestURI().substring(req.getContextPath().length());
    }

    static boolean ehApi(String caminho) {
        return caminho.startsWith("/api/");
    }

    private static boolean liberado(String caminho) {
        return caminho.equals("/login")
                || caminho.equals("/api/auth/login")
                || caminho.startsWith("/api/publico/")
                || caminho.startsWith("/static/")
                || caminho.equals("/favicon.ico");
    }
}
