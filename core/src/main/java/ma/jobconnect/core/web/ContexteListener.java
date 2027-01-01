package ma.jobconnect.core.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.logging.Logger;

/** Journalise le démarrage et l'arrêt de l'application. */
@WebListener
public class ContexteListener implements ServletContextListener {

    private static final Logger JOURNAL = Logger.getLogger("ma.jobconnect");

    @Override
    public void contextInitialized(ServletContextEvent event) {
        JOURNAL.info("Application JobConnect démarrée : " + event.getServletContext().getContextPath());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JOURNAL.info("Application JobConnect arrêtée");
    }
}
