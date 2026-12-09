<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Carrinho - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<header class="topo">
    <div class="container topo-conteudo">
        <h1>Loja Web</h1>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/index.jsp">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a class="ativo" href="${pageContext.request.contextPath}/carrinho">Carrinho <span class="contador">${quantidadeTotal}</span></a>
        </nav>
    </div>
</header>

<main class="container secao">
    <div class="titulo-pagina">
        <div>
            <h2>Meu carrinho</h2>
            <p>Itens guardados na sua sessão.</p>
        </div>
    </div>

    <div class="carrinho-layout">
        <section class="carrinho-produtos">
            <c:if test="${empty itens}">
                <div class="aviso">Seu carrinho está vazio. <a href="${pageContext.request.contextPath}/produtos">Ver produtos</a></div>
            </c:if>
            <c:forEach var="item" items="${itens}">
                <article class="item-carrinho">
                    <div class="item-icone"><c:out value="${item.produto.icone}"/></div>
                    <div class="item-info">
                        <h3><c:out value="${item.produto.nome}"/></h3>
                        <span><fmt:formatNumber value="${item.produto.preco}" type="currency"/></span>
                    </div>
                    <div class="quantidade"><span>Quantidade</span><strong>${item.quantidade}</strong></div>
                    <div class="subtotal"><span>Subtotal</span><strong><fmt:formatNumber value="${item.subtotal}" type="currency"/></strong></div>
                    <button class="btn-remover" type="button" data-id="${item.produto.id}">Remover</button>
                </article>
            </c:forEach>
        </section>

        <aside class="resumo">
            <h3>Resumo do pedido</h3>
            <div class="resumo-linha"><span>Itens</span><strong>${quantidadeTotal}</strong></div>
            <div class="resumo-linha total"><span>Total</span><strong><fmt:formatNumber value="${valorTotal}" type="currency"/></strong></div>
            <c:if test="${not empty itens}">
                <a class="btn btn-primario btn-bloco" href="${pageContext.request.contextPath}/checkout">Finalizar compra</a>
            </c:if>
            <a class="btn btn-secundario btn-bloco" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
            <button class="btn btn-perigo btn-bloco" type="button" id="btn-limpar">Limpar carrinho</button>
        </aside>
    </div>
</main>

<footer><div class="container">Programação para Web I</div></footer>

<script>
    (function () {
        var base = '${pageContext.request.contextPath}';

        function enviarDelete(url) {
            fetch(url, { method: 'DELETE', credentials: 'same-origin' })
                .then(function (r) {
                    if (!r.ok) { throw new Error('Falha (HTTP ' + r.status + ')'); }
                    window.location.reload();
                })
                .catch(function (e) { console.error(e); });
        }

        document.querySelectorAll('.btn-remover').forEach(function (btn) {
            btn.addEventListener('click', function () {
                enviarDelete(base + '/carrinho/itens?id=' + encodeURIComponent(btn.dataset.id));
            });
        });

        var limpar = document.getElementById('btn-limpar');
        if (limpar) {
            limpar.addEventListener('click', function () { enviarDelete(base + '/carrinho'); });
        }
    })();
</script>
</body>
</html>
