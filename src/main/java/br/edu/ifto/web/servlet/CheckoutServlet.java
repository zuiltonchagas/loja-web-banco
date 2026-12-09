package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.util.CarrinhoSessao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

/** GET /checkout: confere os dados antes de confirmar. Acesso protegido pelo AutenticacaoFilter. */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Integer, ItemCarrinho> carrinho = CarrinhoSessao.obter(req);
        if (carrinho == null || carrinho.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/carrinho");
            return;
        }
        req.setAttribute("itens", new ArrayList<>(carrinho.values()));
        req.setAttribute("quantidadeTotal", CarrinhoSessao.quantidadeTotal(carrinho));
        req.setAttribute("valorTotal", CarrinhoSessao.valorTotal(carrinho));
        req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, resp);
    }
}
