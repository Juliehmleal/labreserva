package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * F04: registra no console, a cada requisição, data e hora, usuário (ou anônimo), método,
 * URI, status da resposta e duração em ms. O registro fica no finally para valer também
 * quando a requisição termina em exceção.
 */
public class FiltroAuditoria implements Filter {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        LocalDateTime inicio = LocalDateTime.now();
        long t0 = System.nanoTime();
        String usuarioAntes = usuario(req);
        try {
            chain.doFilter(req, resp);
        } finally {
            long ms = (System.nanoTime() - t0) / 1_000_000;
            // Depois do login o usuário só existe ao fim da requisição; depois do logout, só no começo.
            String usuario = usuario(req);
            if ("anônimo".equals(usuario)) usuario = usuarioAntes;
            String uri = req.getRequestURI() + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
            System.out.printf("[AUDITORIA] %s | %s | %s %s | %d | %d ms%n",
                    FORMATO.format(inicio), usuario, req.getMethod(), uri, resp.getStatus(), ms);
        }
    }

    private static String usuario(HttpServletRequest req) {
        try {
            HttpSession sessao = req.getSession(false);
            Object u = sessao == null ? null : sessao.getAttribute(PaginaBase.ATRIBUTO_USUARIO);
            return u instanceof UsuarioSessao us ? us.getNome() + " (#" + us.getId() + ")" : "anônimo";
        } catch (IllegalStateException sessaoInvalidada) {
            return "anônimo";
        }
    }
}
