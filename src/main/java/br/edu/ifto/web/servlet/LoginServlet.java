package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.UsuarioDAO;
import br.edu.ifto.web.filter.AutenticacaoFilter;
import br.edu.ifto.web.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;


@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    public static final String ATRIBUTO_USUARIO = AutenticacaoFilter.ATRIBUTO_USUARIO;

    private final UsuarioDAO repository = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");

        Usuario usuario = repository.autenticar(email, senha);

        if (usuario == null) {
            req.setAttribute("erro", "Email ou senha inválida.");
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }


        HttpSession session = req.getSession(true);
        req.changeSessionId();
        session.setAttribute(ATRIBUTO_USUARIO, usuario);
        resp.sendRedirect(req.getContextPath() + "/");
    }
}
