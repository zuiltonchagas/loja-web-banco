package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.ProdutoDAO;
import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Produto;
import br.edu.ifto.web.util.CarrinhoSessao;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** POST /carrinho/itens e DELETE /carrinho/itens?id={id} */
@WebServlet("/carrinho/itens")
public class CarrinhoItemServlet extends HttpServlet {
    private final ProdutoDAO repository = new ProdutoDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = lerId(req);
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parâmetro id ausente ou inválido.");
            return;
        }
        Produto produto = repository.buscarPorId(id);
        if (produto == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produto não encontrado.");
            return;
        }
        Map<Integer, ItemCarrinho> carrinho = CarrinhoSessao.obterOuCriar(req);
        ItemCarrinho item = carrinho.get(id);
        if (item == null) {
            carrinho.put(id, new ItemCarrinho(produto, 1));
        } else {
            item.incrementar();
        }
        // Post/Redirect/Get: evita reenvio do formulário ao atualizar a página.
        resp.sendRedirect(req.getContextPath() + "/carrinho");
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = lerId(req);
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parâmetro id ausente ou inválido.");
            return;
        }
        Map<Integer, ItemCarrinho> carrinho = CarrinhoSessao.obter(req);
        if (carrinho == null || carrinho.remove(id) == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Item não está no carrinho.");
            return;
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private Integer lerId(HttpServletRequest req) {
        String valor = req.getParameter("id");
        if (valor == null) return null;
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
