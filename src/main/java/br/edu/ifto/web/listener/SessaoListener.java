package br.edu.ifto.web.listener;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Mantém no ServletContext, no atributo "sessoesAtivas", a quantidade de sessões ativas.
 * O contador é um AtomicInteger: várias requisições criam/destroem sessões ao mesmo tempo.
 */
public class SessaoListener implements HttpSessionListener {
    public static final String ATRIBUTO_SESSOES = "sessoesAtivas";

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        contador(se.getSession().getServletContext()).incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        // nunca fica negativo
        contador(se.getSession().getServletContext()).updateAndGet(n -> n > 0 ? n - 1 : 0);
    }

    private AtomicInteger contador(ServletContext ctx) {
        AtomicInteger c = (AtomicInteger) ctx.getAttribute(ATRIBUTO_SESSOES);
        if (c == null) {
            synchronized (ctx) { // criação única, mesmo com duas sessões nascendo juntas
                c = (AtomicInteger) ctx.getAttribute(ATRIBUTO_SESSOES);
                if (c == null) {
                    c = new AtomicInteger(0);
                    ctx.setAttribute(ATRIBUTO_SESSOES, c);
                }
            }
        }
        return c;
    }
}
