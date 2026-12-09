<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pedido confirmado - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>

<header class="topo">
    <div class="container topo-conteudo">
        <h1>Loja Web</h1>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a href="${pageContext.request.contextPath}/carrinho">Carrinho <span class="contador">0</span></a>
        </nav>
    </div>
</header>

<main class="container secao">

    <h2>Pedido confirmado</h2>
    <div class="mensagem sucesso">
        Pedido nº <strong>${pedido.id}</strong> realizado com sucesso em
        <fmt:formatDate value="${pedido.dataHora}" pattern="dd/MM/yyyy HH:mm"/>.
    </div>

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
                <c:forEach var="item" items="${pedido.itens}">
                    <tr>
                        <td><c:out value="${item.produtoNome}"/></td>
                        <td>${item.quantidade}</td>
                        <td><fmt:formatNumber value="${item.precoUnitario}" type="currency"/></td>
                        <td><fmt:formatNumber value="${item.subtotal}" type="currency"/></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <p>
            <strong>Total do pedido:</strong>
            <fmt:formatNumber value="${pedido.total}" type="currency"/>
        </p>
    </section>

    <p>
        <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
    </p>

</main>

<footer>
    <div class="container">
        Programação para Web I
    </div>
</footer>

</body>
</html>
