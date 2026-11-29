package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.service.Servicos;
import br.edu.ifsp.labreserva.web.Aplicacao;
import br.edu.ifsp.labreserva.web.StatusHttp;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * W04: base dos Page Controllers. Cada página tem o seu servlet, que só traduz a requisição
 * em chamadas ao serviço e escolhe a JSP. Nenhuma regra de negócio fica aqui (L02).
 */
public abstract class PaginaBase extends HttpServlet {

    public static final String ATRIBUTO_USUARIO = "usuario";

    /**
     * W06: exceção da aplicação que escapa de uma página vira o status correspondente (L04),
     * e o web.xml leva às páginas de erro próprias de 403, 404 e 500.
     */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (LabReservaException e) {
            if (resp.isCommitted()) throw e;
            int status = StatusHttp.de(e);
            if (status == HttpServletResponse.SC_INTERNAL_SERVER_ERROR) log("Erro na página " + req.getRequestURI(), e);
            resp.sendError(status, e.getMessage());
        }
    }

    protected Servicos servicos() {
        return Aplicacao.servicos();
    }

    /** Usuário autenticado. O FiltroAutenticacao garante que exista nas páginas protegidas. */
    protected UsuarioSessao usuario(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        return sessao == null ? null : (UsuarioSessao) sessao.getAttribute(ATRIBUTO_USUARIO);
    }

    protected void exibir(HttpServletRequest req, HttpServletResponse resp, String jsp, String titulo)
            throws ServletException, IOException {
        req.setAttribute("titulo", titulo);
        Flash.consumir(req);
        req.getRequestDispatcher("/WEB-INF/jsp/" + jsp + ".jsp").forward(req, resp);
    }

    protected void redirecionar(HttpServletRequest req, HttpServletResponse resp, String caminho) throws IOException {
        resp.sendRedirect(req.getContextPath() + caminho);
    }

    // ---------- conversões de parâmetros (erros viram null; o validator acusa o campo) ----------

    protected static Long longOuNull(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : Long.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected static int intOuZero(String valor) {
        try {
            return valor == null || valor.isBlank() ? 0 : Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    protected static LocalDate dataOuNull(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    protected static LocalTime horaOuNull(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : LocalTime.parse(valor.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
