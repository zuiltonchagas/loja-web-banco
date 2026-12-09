package br.edu.ifto.web.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Protege /produtos, /carrinho, /carrinho/*, /checkout e /pedidos (mapeamento no web.xml).
 * Sem "usuarioLogado" na sessão, redireciona para /login. É o único lugar com essa regra de acesso.
 */
public class AutenticacaoFilter implements Filter {
    public static final String ATRIBUTO_USUARIO = "usuarioLogado";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false); // não cria sessão nova
        boolean autenticado = session != null && session.getAttribute(ATRIBUTO_USUARIO) != null;

        if (autenticado) {
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
