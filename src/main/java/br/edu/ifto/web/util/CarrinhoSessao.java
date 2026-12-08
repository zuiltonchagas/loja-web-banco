package br.edu.ifto.web.util;

import br.edu.ifto.web.model.ItemCarrinho;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Utilitários para acessar o carrinho guardado no atributo "carrinho" da HttpSession. */
public final class CarrinhoSessao {
    public static final String ATRIBUTO = "carrinho";

    private CarrinhoSessao() { }

    /** Retorna o carrinho da sessão (id do produto -> item). Cria sessão e carrinho se necessário. */
    @SuppressWarnings("unchecked")
    public static Map<Integer, ItemCarrinho> obterOuCriar(HttpServletRequest req) {
        HttpSession session = req.getSession(true);
        Map<Integer, ItemCarrinho> carrinho = (Map<Integer, ItemCarrinho>) session.getAttribute(ATRIBUTO);
        if (carrinho == null) {
            carrinho = new LinkedHashMap<>();
            session.setAttribute(ATRIBUTO, carrinho);
        }
        return carrinho;
    }

    /** Retorna o carrinho existente ou null, sem criar sessão. */
    @SuppressWarnings("unchecked")
    public static Map<Integer, ItemCarrinho> obter(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (Map<Integer, ItemCarrinho>) session.getAttribute(ATRIBUTO);
    }

    public static int quantidadeTotal(Map<Integer, ItemCarrinho> carrinho) {
        int total = 0;
        if (carrinho != null) {
            for (ItemCarrinho i : carrinho.values()) total += i.getQuantidade();
        }
        return total;
    }

    public static BigDecimal valorTotal(Map<Integer, ItemCarrinho> carrinho) {
        BigDecimal total = BigDecimal.ZERO;
        if (carrinho != null) {
            for (ItemCarrinho i : carrinho.values()) total = total.add(i.getSubtotal());
        }
        return total;
    }
}
