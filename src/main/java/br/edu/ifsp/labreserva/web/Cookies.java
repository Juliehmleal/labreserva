package br.edu.ifsp.labreserva.web;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Leitura e gravação dos cookies de preferência do usuário (S04 e S05). */
public final class Cookies {

    public static final int TRINTA_DIAS = 30 * 24 * 60 * 60;

    private Cookies() {}

    public static String ler(HttpServletRequest req, String nome) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (c.getName().equals(nome)) return URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8);
        }
        return null;
    }

    /** Cookie HttpOnly (não lido por JavaScript), válido para toda a aplicação. */
    public static void gravar(HttpServletRequest req, HttpServletResponse resp, String nome, String valor, int segundos) {
        Cookie c = new Cookie(nome, URLEncoder.encode(valor, StandardCharsets.UTF_8));
        c.setHttpOnly(true);
        c.setMaxAge(segundos);
        c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        c.setAttribute("SameSite", "Lax");
        resp.addCookie(c);
    }

    public static void apagar(HttpServletRequest req, HttpServletResponse resp, String nome) {
        gravar(req, resp, nome, "", 0);
    }
}
