package br.edu.ifsp.labreserva.listener;

import br.edu.ifsp.labreserva.web.page.PaginaBase;
import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F06: mantém a contagem de usuários on-line exibida no dashboard.
 * Conta as sessões que têm um usuário logado (as JSPs também criam sessões para visitantes
 * anônimos, que não devem entrar na conta). A sessão sai da conta no logout, quando o usuário
 * é removido, ou quando expira (sessionDestroyed).
 */
@WebListener
public class UsuariosOnline implements HttpSessionListener, HttpSessionAttributeListener {

    private static final String ATRIBUTO = UsuariosOnline.class.getName();

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        sessoes(se.getSession().getServletContext()).remove(se.getSession().getId());
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent ev) {
        if (PaginaBase.ATRIBUTO_USUARIO.equals(ev.getName()))
            sessoes(ev.getSession().getServletContext()).add(ev.getSession().getId());
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent ev) {
        if (PaginaBase.ATRIBUTO_USUARIO.equals(ev.getName()))
            sessoes(ev.getSession().getServletContext()).remove(ev.getSession().getId());
    }

    /** Quantidade de sessões com usuário logado neste momento. */
    public static int quantidade(ServletContext ctx) {
        return sessoes(ctx).size();
    }

    @SuppressWarnings("unchecked")
    private static Set<String> sessoes(ServletContext ctx) {
        Object s = ctx.getAttribute(ATRIBUTO);
        if (s == null) {
            synchronized (UsuariosOnline.class) {
                s = ctx.getAttribute(ATRIBUTO);
                if (s == null) {
                    s = ConcurrentHashMap.newKeySet();
                    ctx.setAttribute(ATRIBUTO, s);
                }
            }
        }
        return (Set<String>) s;
    }
}
