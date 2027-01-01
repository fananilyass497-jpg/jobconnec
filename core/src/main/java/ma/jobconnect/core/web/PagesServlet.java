package ma.jobconnect.core.web;

import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import ma.jobconnect.core.recherche.RechercheService;
import ma.jobconnect.core.securite.CsrfFilter;

/** Pages JSP : recherche d'offres (F-05) et formulaire d'upload de documents (F-04). */
@WebServlet({"/recherche", "/documents/formulaire"})
public class PagesServlet extends HttpServlet {

    private static final int TAILLE_PAGE = 10;

    @EJB
    RechercheService recherche;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/recherche".equals(req.getServletPath())) {
            afficherRecherche(req, resp);
        } else {
            afficherFormulaireDocument(req, resp);
        }
    }

    private void afficherRecherche(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        RechercheService.CriteresOffre criteres = new RechercheService.CriteresOffre(
                req.getParameter("competence"), req.getParameter("ville"), null, null);
        int page = entier(req.getParameter("page"));
        req.setAttribute("resultats", recherche.rechercherOffres(criteres, page, TAILLE_PAGE));
        transmettre(req, resp, "/WEB-INF/jsp/recherche-offres.jsp");
    }

    private void afficherFormulaireDocument(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(true);
        req.setAttribute("csrfToken", CsrfFilter.jetonPour(session));
        req.setAttribute("profilId", req.getParameter("profilId"));
        transmettre(req, resp, "/WEB-INF/jsp/upload-document.jsp");
    }

    private static void transmettre(HttpServletRequest req, HttpServletResponse resp, String jsp)
            throws ServletException, IOException {
        RequestDispatcher vue = req.getRequestDispatcher(jsp);
        vue.forward(req, resp);
    }

    /** Numéro de page : 0 si absent, invalide ou négatif. */
    static int entier(String valeur) {
        try {
            int n = Integer.parseInt(valeur);
            return n < 0 ? 0 : n;
        } catch (NumberFormatException | NullPointerException e) {
            return 0;
        }
    }
}
