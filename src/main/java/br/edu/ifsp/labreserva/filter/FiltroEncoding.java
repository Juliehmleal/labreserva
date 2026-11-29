package br.edu.ifsp.labreserva.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * F01: requisições e respostas em UTF-8 em toda a aplicação. Precisa ser o primeiro filtro,
 * antes de qualquer leitura de parâmetro, senão o Tomcat já decodificou com outra codificação.
 */
public class FiltroEncoding implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        chain.doFilter(req, resp);
    }
}
