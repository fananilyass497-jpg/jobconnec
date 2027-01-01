package ma.jobconnect.core.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.security.enterprise.SecurityContext;
import java.lang.reflect.Method;
import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * RM-08 : chaque appel réussi d'une méthode @Audited est tracé (utilisateur, action, date).
 * Le journal est en insertion seule : AuditLog n'a aucun setter.
 */
@ExtendWith(MockitoExtension.class)
class RM08Test {

    @Mock
    EntityManager em;

    @Mock
    SecurityContext securite;

    @Mock
    InvocationContext contexte;

    @InjectMocks
    AuditInterceptor intercepteur;

    /** Méthode de test réelle pour alimenter getMethod(). */
    @SuppressWarnings("unused")
    public Object lireCv(Long candidatId) {
        return null;
    }

    @Test
    void appelReussiEstTrace() throws Exception {
        Method m = RM08Test.class.getMethod("lireCv", Long.class);
        when(contexte.getMethod()).thenReturn(m);
        when(contexte.proceed()).thenReturn("cv-du-candidat");
        Principal recruteur = () -> "recruteur1";
        when(securite.getCallerPrincipal()).thenReturn(recruteur);

        Object resultat = intercepteur.auditer(contexte);

        assertEquals("cv-du-candidat", resultat);
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(em).persist(captor.capture());
        assertEquals("recruteur1", captor.getValue().getUtilisateur());
        assertEquals("RM08Test.lireCv", captor.getValue().getAction());
    }

    @Test
    void appelEnEchecNeLaissePasDeTrace() throws Exception {
        when(contexte.proceed()).thenThrow(new IllegalStateException("accès refusé"));

        assertThrows(IllegalStateException.class, () -> intercepteur.auditer(contexte));
        verify(em, never()).persist(any());
    }
}
