package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.util.CarrinhoSessao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

/** GET /carrinho e DELETE /carrinho */
@WebServlet("/carrinho")
public class CarrinhoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Integer, ItemCarrinho> carrinho = CarrinhoSessao.obter(req);
        req.setAttribute("itens", carrinho == null ? new ArrayList<ItemCarrinho>() : new ArrayList<>(carrinho.values()));
        req.setAttribute("quantidadeTotal", CarrinhoSessao.quantidadeTotal(carrinho));
        req.setAttribute("valorTotal", CarrinhoSessao.valorTotal(carrinho));
        req.getRequestDispatcher("/WEB-INF/views/carrinho.jsp").forward(req, resp);
    }

    /** Limpa somente atributo "carrinho"; sessão (e outros atributos) permanece. */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.removeAttribute(CarrinhoSessao.ATRIBUTO);
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
