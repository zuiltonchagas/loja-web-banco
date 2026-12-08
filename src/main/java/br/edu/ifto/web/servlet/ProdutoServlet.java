package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.ProdutoDAO;
import br.edu.ifto.web.util.CarrinhoSessao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** GET /produtos */
@WebServlet("/produtos")
public class ProdutoServlet extends HttpServlet {
    private final ProdutoDAO repository = new ProdutoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("produtos", repository.listarTodos());
        req.setAttribute("quantidadeTotal", CarrinhoSessao.quantidadeTotal(CarrinhoSessao.obter(req)));
        req.getRequestDispatcher("/WEB-INF/views/produtos.jsp").forward(req, resp);
    }
}
