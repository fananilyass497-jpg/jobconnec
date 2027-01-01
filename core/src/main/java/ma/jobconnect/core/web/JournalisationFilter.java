package ma.jobconnect.core.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.logging.Logger;

/** Journalise chaque requête : méthode, chemin et durée (traçabilité). */
@WebFilter("/*")
public class JournalisationFilter implements Filter {

    private static final Logger JOURNAL = Logger.getLogger("ma.jobconnect.acces");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        long debut = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long ms = (System.nanoTime() - debut) / 1_000_000;
            if (request instanceof HttpServletRequest http) {
                String chemin = http.getRequestURI().replaceAll("[\\r\\n]", "_");
                JOURNAL.info(() -> http.getMethod() + " " + chemin + " " + ms + " ms");
            }
        }
    }
}
