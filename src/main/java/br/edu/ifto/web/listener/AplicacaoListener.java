package br.edu.ifto.web.listener;

import br.edu.ifto.web.dao.ConnectionFactory;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.sql.Connection;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Na inicialização: registra "inicioAplicacao" no ServletContext e testa a conexão com o PostgreSQL. */
public class AplicacaoListener implements ServletContextListener {
    public static final String ATRIBUTO_INICIO = "inicioAplicacao";
    private static final Logger LOG = Logger.getLogger(AplicacaoListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute(ATRIBUTO_INICIO, new Date());

        try (Connection con = new ConnectionFactory().getConnection()) {
            LOG.info("Conexão com o PostgreSQL OK: " + con.getMetaData().getURL());
        } catch (Exception e) {
            // Não derruba a aplicação: o banco pode ainda estar subindo. Os DAOs abrem conexão a cada uso.
            LOG.log(Level.SEVERE, "FALHA ao conectar no PostgreSQL na inicialização", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // nada a liberar: nenhuma Connection é mantida
    }
}
