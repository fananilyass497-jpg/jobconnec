package ma.jobconnect.core.securite;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Jeton CSRF sur tous les POST (S-09). Le jeton est en session et doit revenir
 * dans le paramètre csrfToken de chaque formulaire.
 */
@WebFilter("/*")
public class CsrfFilter implements Filter {

    public static final String ATTRIBUT_SESSION = "csrfToken";
    public static final String PARAMETRE = "csrfToken";
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    /** Jeton de la session, créé si absent. À inclure dans chaque formulaire JSP. */
    public static String jetonPour(HttpSession session) {
        Object existant = session.getAttribute(ATTRIBUT_SESSION);
        if (existant != null) {
            return (String) existant;
        }
        byte[] octets = new byte[32];
        ALEATOIRE.nextBytes(octets);
        String jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
        session.setAttribute(ATTRIBUT_SESSION, jeton);
        return jeton;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if ("POST".equalsIgnoreCase(req.getMethod()) && !jetonValide(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Jeton CSRF invalide");
            return;
        }
        chain.doFilter(request, response);
    }

    private static boolean jetonValide(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Object attendu = session == null ? null : session.getAttribute(ATTRIBUT_SESSION);
        String recu = req.getParameter(PARAMETRE);
        if (attendu == null || recu == null) {
            return false;
        }
        return MessageDigest.isEqual(((String) attendu).getBytes(StandardCharsets.UTF_8),
                recu.getBytes(StandardCharsets.UTF_8));
    }
}
