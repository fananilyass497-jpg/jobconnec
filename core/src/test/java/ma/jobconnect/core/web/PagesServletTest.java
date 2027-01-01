package ma.jobconnect.core.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.recherche.RechercheService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pages JSP : la recherche passe par le service paginé ; le formulaire reçoit un jeton CSRF. */
@ExtendWith(MockitoExtension.class)
class PagesServletTest {

    @Mock
    HttpServletRequest req;

    @Mock
    HttpServletResponse resp;

    @Mock
    RequestDispatcher vue;

    @Mock
    HttpSession session;

    @Mock
    RechercheService recherche;

    @InjectMocks
    PagesServlet servlet;

    @Test
    void rechercheAppelleLeServiceEtAfficheLaJsp() throws Exception {
        when(req.getServletPath()).thenReturn("/recherche");
        when(req.getParameter("ville")).thenReturn("Rabat");
        when(req.getParameter("competence")).thenReturn(null);
        when(req.getParameter("page")).thenReturn("2");
        when(recherche.rechercherOffres(any(), eq(2), anyInt()))
                .thenReturn(new RechercheService.PageResultat<Offre>(List.of(), 0, 2, 10));
        when(req.getRequestDispatcher("/WEB-INF/jsp/recherche-offres.jsp")).thenReturn(vue);

        servlet.doGet(req, resp);

        verify(req).setAttribute(eq("resultats"), any());
        verify(vue).forward(req, resp);
    }

    @Test
    void formulaireDocumentRecoitUnJetonCsrf() throws Exception {
        when(req.getServletPath()).thenReturn("/documents/formulaire");
        when(req.getSession(true)).thenReturn(session);
        when(req.getRequestDispatcher("/WEB-INF/jsp/upload-document.jsp")).thenReturn(vue);

        servlet.doGet(req, resp);

        verify(req).setAttribute(eq("csrfToken"), any());
        verify(vue).forward(req, resp);
    }

    @Test
    void pageInvalideVautZero() {
        org.junit.jupiter.api.Assertions.assertEquals(0, PagesServlet.entier("abc"));
        org.junit.jupiter.api.Assertions.assertEquals(0, PagesServlet.entier(null));
        org.junit.jupiter.api.Assertions.assertEquals(0, PagesServlet.entier("-3"));
        org.junit.jupiter.api.Assertions.assertEquals(4, PagesServlet.entier("4"));
    }
}
