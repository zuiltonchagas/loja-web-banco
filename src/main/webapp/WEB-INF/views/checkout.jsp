<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Finalizar Pedido - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>

<header class="topo">
    <div class="container topo-conteudo">
        <h1>Loja Web</h1>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a href="${pageContext.request.contextPath}/carrinho">Carrinho <span class="contador">${quantidadeTotal}</span></a>
        </nav>
    </div>
</header>

<main class="container secao">

    <h2>Finalizar pedido</h2>
    <p>Confira os dados antes de confirmar a compra.</p>

    <c:if test="${not empty erro}">
        <div class="mensagem erro"><c:out value="${erro}"/></div>
    </c:if>

    <section class="card">
        <h3>Cliente</h3>
        <p><strong>Nome:</strong> <c:out value="${sessionScope.usuarioLogado.nome}"/></p>
        <p><strong>E-mail:</strong> <c:out value="${sessionScope.usuarioLogado.email}"/></p>
    </section>

    <section class="card">
        <h3>Itens do pedido</h3>

        <table class="tabela-itens">
            <thead>
                <tr>
                    <th>Produto</th>
                    <th>Quantidade</th>
                    <th>Preço</th>
                    <th>Subtotal</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${itens}">
                    <tr>
                        <td><c:out value="${item.produto.nome}"/></td>
                        <td>${item.quantidade}</td>
                        <td><fmt:formatNumber value="${item.produto.preco}" type="currency"/></td>
                        <td><fmt:formatNumber value="${item.subtotal}" type="currency"/></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <p>
            <strong>Total do pedido:</strong>
            <fmt:formatNumber value="${valorTotal}" type="currency"/>
        </p>
    </section>

    <form action="${pageContext.request.contextPath}/pedidos" method="post">
        <button class="btn btn-primario" type="submit">
            Confirmar pedido
        </button>
    </form>

    <p>
        <a href="${pageContext.request.contextPath}/carrinho">Voltar ao carrinho</a>
    </p>

</main>

<footer>
    <div class="container">
        Programação para Web I
    </div>
</footer>

</body>
</html>
