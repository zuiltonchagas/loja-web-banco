# Loja Web — PostgreSQL, Filters, Listeners e Checkout

**Aluno:** _(preencha com seu nome)_
**Disciplina:** Programação para Web I

Loja virtual em Java Web (Servlets + JSP/JSTL, Tomcat 9, Java 21). Os dados vêm de um **PostgreSQL** via JDBC/DAO; o usuário (`usuarioLogado`) e o carrinho (`carrinho`) ficam na `HttpSession`; um **Servlet Filter** protege as páginas restritas; **Listeners** registram o início da aplicação e contam as sessões ativas; e o **checkout** grava o pedido e seus itens em uma única transação JDBC.

## Executar no GitHub Codespaces

1. No repositório, **Code → Codespaces → Create codespace on main**.
2. O `.devcontainer` executa `docker compose up -d --build`, que compila a aplicação (Maven, dentro do Docker) e sobe dois contêineres: `app` (Tomcat) e `db` (PostgreSQL 16, com `init.sql` aplicado na primeira subida). A primeira vez leva alguns minutos.
3. Aba **Ports** → porta **8081** → botão direito → **Port Visibility → Public** (o devcontainer tenta fazer isso sozinho; confirme que está *Public*).
4. Abra o endereço da porta 8081: `https://<nome-do-codespace>-8081.app.github.dev/`.
5. Para acompanhar: `docker compose logs -f app`. Para recriar o banco do zero: `docker compose down -v && docker compose up -d --build`.

> Teste a URL pública em uma janela anônima antes de entregar. O Codespace precisa estar **em execução** quando o professor acessar (ele hiberna após inatividade).

### Executar localmente (Docker)

```bash
docker compose up --build      # http://localhost:8081/
```

### Sem Docker

Precisa de PostgreSQL com banco `loja` e usuário `aluno` / `aluno123`:

```bash
psql -U aluno -d loja -f src/main/resources/db/init.sql
mvn package                    # gera target/loja-web-banco.war
```

Implante o WAR em um Tomcat 9. A conexão usa as variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (padrões: `localhost`, `5432`, `loja`, `aluno`, `aluno123`).

## Credenciais de teste

| Nome | E-mail | Senha |
|------|--------|-------|
| Administrador | adm@adm.com | 123 |
| Usuario | user@user.com | 123 |

## Endpoints principais

| Método | URL | Acesso | Função |
|--------|-----|--------|--------|
| GET | `/` | público | Página inicial (saudação, data de início da aplicação, sessões ativas) |
| GET/POST | `/login` | público | Formulário e autenticação (consulta o banco) |
| GET/POST | `/logout` | público | Invalida a sessão |
| GET | `/assets/*` | público | CSS e demais recursos estáticos |
| GET | `/produtos` | **protegido** | Lista produtos do PostgreSQL |
| GET | `/carrinho` | **protegido** | Carrinho da sessão (botão **Finalizar compra**) |
| POST | `/carrinho/itens` | **protegido** | Adiciona produto (`id`) |
| DELETE | `/carrinho/itens?id=` | **protegido** | Remove um item |
| DELETE | `/carrinho` | **protegido** | Limpa o carrinho |
| GET | `/checkout` | **protegido** | Confere cliente, itens, subtotais e total |
| POST | `/pedidos` | **protegido** | Grava pedido + itens (transação) e redireciona para a confirmação |
| GET | `/pedidos?id=N` | **protegido** | Confirmação do pedido N (somente do próprio usuário) |

Sem login, qualquer rota protegida redireciona para `/login`.

## Como testar o fechamento do pedido

1. Acesse `/produtos` sem login → deve redirecionar para `/login`.
2. Entre com `adm@adm.com` / `123`. Em `/produtos`, adicione alguns itens (ex.: 2× Mouse e 1× Headset).
3. Em `/carrinho`, clique em **Finalizar compra** → `/checkout` mostra nome, e-mail, itens, quantidades, subtotais e total (R$ 340,00 no exemplo).
4. Clique em **Confirmar pedido** → página de confirmação com o número do pedido; o carrinho fica vazio.
5. Confira no banco:
   ```bash
   docker compose exec db psql -U aluno -d loja -c "SELECT * FROM pedido;" -c "SELECT * FROM pedido_item;"
   ```
6. **Rollback:** pare o banco no meio (`docker compose stop db`), confirme o pedido → mensagem de erro, carrinho **preservado**, nada gravado. Suba de novo com `docker compose start db`.
7. **Sessões:** na página inicial, "Sessões ativas" sobe a cada novo navegador/aba anônima e cai após **Sair** (logout invalida a sessão).

## Arquitetura

```
EncodingFilter  →  AutenticacaoFilter  →  Servlet  →  DAO  →  PostgreSQL
 (/*)               (/produtos, /carrinho, /carrinho/*, /checkout, /pedidos)
```

```
src/main/java/br/edu/ifto/web/
  dao/       ConnectionFactory, UsuarioDAO, ProdutoDAO, PedidoDAO
  filter/    EncodingFilter, AutenticacaoFilter
  listener/  AplicacaoListener (inicioAplicacao + teste do banco), SessaoListener (sessoesAtivas)
  model/     Usuario, Produto, ItemCarrinho, Pedido, PedidoItem
  servlet/   Login, Logout, Produto, Carrinho, CarrinhoItem, Checkout, Pedido
  util/      CarrinhoSessao
src/main/resources/db/init.sql
src/main/webapp/  index.jsp, WEB-INF/{web.xml, views/*.jsp}, META-INF/context.xml, assets/css/style.css
.devcontainer/devcontainer.json
```

### Banco de dados

`usuario(id, nome, email, senha, ativo)` · `produto(id, nome, descricao, icone, preco, ativo)` · `pedido(id, usuario_id → usuario, data_hora, total)` · `pedido_item(id, pedido_id → pedido, produto_id → produto, quantidade, preco_unitario)`.

## Decisões

- **Filter único para acesso:** os servlets não repetem checagem de login. A ordem (Encoding → Autenticação) vem da ordem dos `<filter-mapping>` no `web.xml`; `/`, `/login` e `/assets/*` não estão mapeados no filtro de autenticação, então continuam públicos.
- **Transação:** `PedidoDAO.salvar` usa `setAutoCommit(false)`, grava `pedido` e `pedido_item` e dá `commit()`; em qualquer erro, `rollback()`. O carrinho só é limpo depois do sucesso.
- **Sem `Connection` em escopo compartilhado:** cada DAO abre e fecha a sua conexão (`try-with-resources`).
- **Contador de sessões:** `AtomicInteger` no `ServletContext`. O `context.xml` desliga a persistência de sessões do Tomcat, pois sessões restauradas após reinício não disparam `sessionCreated` e desalinhariam a contagem. Páginas JSP criam sessão por padrão, então visitantes anônimos da home também contam.
- **Preço no pedido:** `preco_unitario` guarda o preço no momento da compra.
- **Senhas:** hash bcrypt via `pgcrypto` (`senha = crypt(?, senha)`); SQL sempre com `PreparedStatement`.
- Se você já tinha um volume de banco da etapa anterior (tabelas `usuarios`/`produtos`), rode `docker compose down -v` para o novo `init.sql` ser aplicado.
