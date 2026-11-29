package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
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
import java.util.List;
import java.util.regex.Pattern;

/**
 * F03: páginas /admin/* e rotas administrativas da API exigem perfil ADMIN; os demais
 * recebem 403 (página de erro na web, JSON na API). Roda depois da autenticação, então
 * aqui já existe um usuário na sessão. O serviço repete a verificação (defesa em profundidade).
 */
public class FiltroAutorizacao implements Filter {

    /** Rotas administrativas da API (tabela 5.2), no formato "MÉTODO caminho". */
    private static final List<Pattern> ROTAS_ADMIN_API = List.of(
            Pattern.compile("POST /api/laboratorios"),
            Pattern.compile("PUT /api/laboratorios/[^/]+"),
            Pattern.compile("PATCH /api/reservas/[^/]+/aprovar"),
            Pattern.compile("PATCH /api/reservas/[^/]+/recusar"),
            Pattern.compile("GET /api/dashboard"));

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String caminho = FiltroAutenticacao.caminho(req);

        if (!exigeAdmin(req.getMethod().toUpperCase(), caminho) || ehAdmin(req)) {
            chain.doFilter(req, resp);
            return;
        }

        if (FiltroAutenticacao.ehApi(caminho)) {
            FrontController.erro(req, resp, HttpServletResponse.SC_FORBIDDEN, "Acesso restrito ao administrador.");
        } else {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    private static boolean exigeAdmin(String metodo, String caminho) {
        if (caminho.startsWith("/admin/") || caminho.equals("/admin")) return true;
        String rota = metodo + " " + caminho;
        return ROTAS_ADMIN_API.stream().anyMatch(p -> p.matcher(rota).matches());
    }

    private static boolean ehAdmin(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        Object u = sessao == null ? null : sessao.getAttribute(PaginaBase.ATRIBUTO_USUARIO);
        return u instanceof UsuarioSessao us && us.isAdmin();
    }
}
