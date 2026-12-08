# Loja Web — Banco de dados (PostgreSQL + JDBC)

Atividade prática de Programação para Web I. Evolução da loja web com sessão: produtos e usuários agora vêm de um **banco PostgreSQL** (via JDBC/DAO) em vez de listas em memória. O carrinho continua na `HttpSession`.

## Como executar

### Com Docker (recomendado)

```bash
docker compose up --build
```

Acesse http://localhost:8081/ — sobem dois contêineres: `app` (Tomcat 9 + Java 21) e `db` (PostgreSQL 16, com `init.sql` aplicado na primeira subida).

Para recriar o banco do zero: `docker compose down -v && docker compose up --build`.

### GitHub Codespaces

1. Suba o projeto para um repositório no GitHub e abra em **Code → Codespaces → Create codespace**.
2. O `.devcontainer` sobe `docker compose up -d --build` sozinho.
3. Aba **Ports** → porta **8081** → botão direito → **Port Visibility → Public**.
4. Entregue o link da porta 8081 (`https://<nome>-8081.app.github.dev/`).

### Sem Docker

Precisa de um PostgreSQL local com o banco `loja` e o usuário `aluno` / `aluno123`:

```bash
psql -U aluno -d loja -f src/main/resources/db/init.sql
mvn package        # gera target/loja-web-banco.war
```

Implante o WAR em um Tomcat 9. A conexão usa as variáveis de ambiente `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (padrões: `localhost`, `5432`, `loja`, `aluno`, `aluno123`).

## Usuários de teste

| E-mail | Senha |
|--------|-------|
| adm@adm.com | 123 |
| user@user.com | 123 |

## Endpoints

| Método | URL | Responsabilidade |
|--------|-----|------------------|
| GET | `/produtos` | Lista os produtos (**lidos do banco**) |
| GET | `/carrinho` | Exibe o carrinho da sessão atual |
| POST | `/carrinho/itens` | Adiciona produto (parâmetro `id`, **consultado no banco**); redireciona (PRG) para `/carrinho` |
| DELETE | `/carrinho/itens?id={id}` | Remove um item (204; 400 se `id` inválido; 404 se não estiver no carrinho) |
| DELETE | `/carrinho` | Limpa o carrinho (204) |
| GET/POST | `/login` | Autentica o usuário **consultando o banco** |
| GET/POST | `/logout` | Encerra a sessão |

## O que mudou em relação à versão em memória

| Antes | Agora |
|-------|-------|
| `ProdutoMemoriaRepository` (Map) | `dao/ProdutoDAO` (JDBC, tabela `produtos`) |
| `UsuarioMemoriaRepository` (Map) | `dao/UsuarioDAO` (JDBC, tabela `usuarios`) |
| — | `dao/ConnectionFactory` (conexão via variáveis de ambiente) |
| — | `src/main/resources/db/init.sql` (tabelas + dados iniciais) |
| `pom.xml` sem driver | dependência `org.postgresql:postgresql:42.7.4` |
| `docker-compose.yml` só com a app | app + PostgreSQL com healthcheck |

Os servlets mudaram apenas na troca do repositório pelo DAO; as JSPs e o CSS são os mesmos.

## Decisões

- Todo SQL usa `PreparedStatement` (sem concatenar entrada do usuário), com `try-with-resources` para fechar conexão, statement e resultado.
- As senhas ficam no banco como hash **bcrypt** (extensão `pgcrypto`); a conferência é feita por `senha = crypt(?, senha)`. A classe `Usuario` não carrega mais a senha.
- `init.sql` é idempotente (`IF NOT EXISTS`, `ON CONFLICT DO NOTHING`) e realinha as sequências (`setval`) depois de inserir ids fixos.
- O carrinho segue como `Map<Integer, ItemCarrinho>` no atributo de sessão `carrinho`: cada visitante tem o seu e nada é compartilhado em `static`.

## Estrutura

```
src/main/java/br/edu/ifto/web/
  dao/      ConnectionFactory, ProdutoDAO, UsuarioDAO
  model/    Produto, ItemCarrinho, Usuario
  servlet/  ProdutoServlet, CarrinhoServlet, CarrinhoItemServlet, LoginServlet, LogoutServlet
  util/     CarrinhoSessao
src/main/resources/db/init.sql
src/main/webapp/  index.jsp, WEB-INF/views/*.jsp, assets/css/style.css
.devcontainer/devcontainer.json
```

## Testes manuais

1. `/produtos` mostra os 5 produtos vindos do banco. Altere um preço (`UPDATE produtos SET preco = 99 WHERE id = 2;`) e recarregue: o novo valor aparece sem reiniciar a app.
2. Adicione itens e confira `/carrinho`; `DELETE /carrinho/itens?id=2` remove só o item; `DELETE /carrinho` limpa.
3. `POST /carrinho/itens` com `id=999` → 404; sem `id` → 400.
4. Login com `adm@adm.com` / `123` mostra "Olá, Administrador!"; senha errada mostra o erro.
5. `docker compose restart app`: os produtos continuam lá (estão no banco, não na memória).
