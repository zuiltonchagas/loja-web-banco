package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.PedidoDAO;
import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.Usuario;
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
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * POST /pedidos: grava o pedido; GET /pedidos?id=N: confirmação do pedido N (somente do próprio usuário).
 * A autenticação é feita pelo AutenticacaoFilter, então aqui a sessão e o usuário sempre existem.
 */
@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(PedidoServlet.class.getName());

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Usuario usuario = (Usuario) session.getAttribute(LoginServlet.ATRIBUTO_USUARIO);
        Map<Integer, ItemCarrinho> carrinho = CarrinhoSessao.obter(req);

        if (carrinho == null || carrinho.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/carrinho");
            return;
        }

        try {
            int pedidoId = pedidoDAO.salvar(usuario, new ArrayList<>(carrinho.values()));
            // Só chega aqui se o commit deu certo: agora é seguro limpar o carrinho.
            session.removeAttribute(CarrinhoSessao.ATRIBUTO);
            // Post/Redirect/Get: atualizar a página de confirmação não grava o pedido de novo.
            resp.sendRedirect(req.getContextPath() + "/pedidos?id=" + pedidoId);
        } catch (RuntimeException e) {
            // Rollback já feito no DAO; o carrinho foi preservado.
            LOG.log(Level.SEVERE, "Falha ao gravar o pedido", e);
            req.setAttribute("erro", "Não foi possível gravar o pedido. Seu carrinho foi mantido; tente novamente.");
            req.setAttribute("itens", new ArrayList<>(carrinho.values()));
            req.setAttribute("quantidadeTotal", CarrinhoSessao.quantidadeTotal(carrinho));
            req.setAttribute("valorTotal", CarrinhoSessao.valorTotal(carrinho));
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession(false).getAttribute(LoginServlet.ATRIBUTO_USUARIO);

        Pedido pedido = null;
        try {
            pedido = pedidoDAO.buscarPorIdDoUsuario(Integer.parseInt(req.getParameter("id")), usuario.getId());
        } catch (NumberFormatException e) {
            // id ausente ou inválido: cai no redirecionamento abaixo
        }
        if (pedido == null) {
            resp.sendRedirect(req.getContextPath() + "/produtos");
            return;
        }
        req.setAttribute("pedido", pedido);
        req.getRequestDispatcher("/WEB-INF/views/pedido.jsp").forward(req, resp);
    }
}
