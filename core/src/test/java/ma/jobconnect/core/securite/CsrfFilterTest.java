package ma.jobconnect.core.securite;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** S-09 : jeton CSRF obligatoire sur tous les POST. */
@ExtendWith(MockitoExtension.class)
class CsrfFilterTest {

    @Mock
    HttpServletRequest req;

    @Mock
    HttpServletResponse resp;

    @Mock
    HttpSession session;

    @Mock
    FilterChain chain;

    private final CsrfFilter filtre = new CsrfFilter();

    @Test
    void postSansSessionEstRefuse() throws Exception {
        when(req.getMethod()).thenReturn("POST");
        when(req.getSession(false)).thenReturn(null);

        filtre.doFilter(req, resp, chain);

        verify(resp).sendError(403, "Jeton CSRF invalide");
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void postAvecMauvaisJetonEstRefuse() throws Exception {
        when(req.getMethod()).thenReturn("POST");
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(CsrfFilter.ATTRIBUT_SESSION)).thenReturn("abc");
        when(req.getParameter(CsrfFilter.PARAMETRE)).thenReturn("xyz");

        filtre.doFilter(req, resp, chain);

        verify(resp).sendError(403, "Jeton CSRF invalide");
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void postAvecBonJetonEstLaisse() throws Exception {
        when(req.getMethod()).thenReturn("POST");
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(CsrfFilter.ATTRIBUT_SESSION)).thenReturn("abc");
        when(req.getParameter(CsrfFilter.PARAMETRE)).thenReturn("abc");

        filtre.doFilter(req, resp, chain);

        verify(chain).doFilter(req, resp);
    }

    @Test
    void getNeDemandePasDeJeton() throws Exception {
        when(req.getMethod()).thenReturn("GET");

        filtre.doFilter(req, resp, chain);

        verify(chain).doFilter(req, resp);
    }

    @Test
    void jetonCreeEtStockeEnSession() {
        when(session.getAttribute(CsrfFilter.ATTRIBUT_SESSION)).thenReturn(null);

        String jeton = CsrfFilter.jetonPour(session);

        assertTrue(jeton.length() >= 40);
        verify(session).setAttribute(eq(CsrfFilter.ATTRIBUT_SESSION), eq(jeton));
    }
}
