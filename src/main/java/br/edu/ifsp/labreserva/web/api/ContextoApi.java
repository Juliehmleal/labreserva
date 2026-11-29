package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.NaoAutenticadoException;
import br.edu.ifsp.labreserva.service.Servicos;
import br.edu.ifsp.labreserva.web.Aplicacao;
import br.edu.ifsp.labreserva.web.page.PaginaBase;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.Reader;
import java.util.Map;

/** Tudo de que um Command precisa: requisição, resposta, parâmetros de rota, usuário e JSON. */
public class ContextoApi {

    public static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private final HttpServletRequest req;
    private final HttpServletResponse resp;
    private final Map<String, String> parametrosRota;

    public ContextoApi(HttpServletRequest req, HttpServletResponse resp, Map<String, String> parametrosRota) {
        this.req = req;
        this.resp = resp;
        this.parametrosRota = parametrosRota;
    }

    public HttpServletRequest requisicao() { return req; }
    public HttpServletResponse resposta() { return resp; }

    public Servicos servicos() { return Aplicacao.servicos(); }

    /** Usuário da sessão; sem sessão, 401 (o filtro de autenticação normalmente já barrou antes). */
    public UsuarioSessao usuario() {
        HttpSession sessao = req.getSession(false);
        Object u = sessao == null ? null : sessao.getAttribute(PaginaBase.ATRIBUTO_USUARIO);
        if (u == null) throw new NaoAutenticadoException("Não autenticado.");
        return (UsuarioSessao) u;
    }

    /** Parâmetro {nome} da rota convertido em número; valor inválido é 400. */
    public long idDaRota(String nome) {
        String v = parametrosRota.get(nome);
        try {
            return Long.parseLong(v);
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("Identificador inválido: " + v);
        }
    }

    public String parametro(String nome) {
        String v = req.getParameter(nome);
        return v == null || v.isBlank() ? null : v.trim();
    }

    /** Lê o corpo JSON para um DTO de entrada. Corpo vazio ou malformado é 400. */
    public <T> T corpo(Class<T> tipo) throws IOException {
        try (Reader in = req.getReader()) {
            T obj = GSON.fromJson(in, tipo);
            if (obj == null) throw new DadosInvalidosException("Corpo da requisição vazio.");
            return obj;
        } catch (JsonParseException e) {
            throw new DadosInvalidosException("JSON inválido.");
        }
    }

    public void json(int status, Object dto) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        GSON.toJson(dto, resp.getWriter());
    }

    public void ok(Object dto) throws IOException {
        json(HttpServletResponse.SC_OK, dto);
    }

    public void criado(Object dto) throws IOException {
        json(HttpServletResponse.SC_CREATED, dto);
    }

    public void semConteudo() {
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
