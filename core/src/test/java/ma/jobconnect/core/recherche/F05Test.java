package ma.jobconnect.core.recherche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import ma.jobconnect.core.offre.Offre;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** F-05 : recherche paginée, valeurs toujours en paramètres (S-11). */
@ExtendWith(MockitoExtension.class)
class F05Test {

    @Mock
    EntityManager em;

    @Mock
    TypedQuery<Offre> qOffres;

    @Mock
    TypedQuery<Long> qCount;

    @InjectMocks
    RechercheService service;

    @Test
    void recherchePaginee() {
        Offre offre = mock(Offre.class);
        when(em.createQuery(anyString(), eq(Offre.class))).thenReturn(qOffres);
        when(em.createQuery(anyString(), eq(Long.class))).thenReturn(qCount);
        when(qOffres.setParameter(anyString(), any())).thenReturn(qOffres);
        when(qOffres.setFirstResult(anyInt())).thenReturn(qOffres);
        when(qOffres.setMaxResults(anyInt())).thenReturn(qOffres);
        when(qOffres.getResultList()).thenReturn(List.of(offre));
        when(qCount.setParameter(anyString(), any())).thenReturn(qCount);
        when(qCount.getSingleResult()).thenReturn(12L);

        RechercheService.PageResultat<Offre> page = service.rechercherOffres(
                new RechercheService.CriteresOffre(null, "Rabat", null, 5000), 2, 5);

        verify(qOffres).setFirstResult(10);
        verify(qOffres).setMaxResults(5);
        assertEquals(1, page.contenu().size());
        assertEquals(12L, page.total());
        assertEquals(2, page.page());
    }

    @Test
    void valeursSaisiesNeSontJamaisConcatenees() {
        when(em.createQuery(anyString(), eq(Offre.class))).thenReturn(qOffres);
        when(em.createQuery(anyString(), eq(Long.class))).thenReturn(qCount);
        when(qOffres.setParameter(anyString(), any())).thenReturn(qOffres);
        when(qOffres.setFirstResult(anyInt())).thenReturn(qOffres);
        when(qOffres.setMaxResults(anyInt())).thenReturn(qOffres);
        when(qOffres.getResultList()).thenReturn(List.of());
        when(qCount.setParameter(anyString(), any())).thenReturn(qCount);
        when(qCount.getSingleResult()).thenReturn(0L);

        service.rechercherOffres(new RechercheService.CriteresOffre("Java", "Rabat", null, null), 0, 10);

        ArgumentCaptor<String> jpql = ArgumentCaptor.forClass(String.class);
        verify(em).createQuery(jpql.capture(), eq(Offre.class));
        assertTrue(jpql.getValue().contains(":ville"));
        assertTrue(jpql.getValue().contains(":competence"));
        assertFalse(jpql.getValue().contains("Rabat"));
        assertFalse(jpql.getValue().contains("Java"));
    }

    @Test
    void paginationInvalideEstRefusee() {
        RechercheService.CriteresOffre vide = new RechercheService.CriteresOffre(null, null, null, null);
        assertThrows(IllegalArgumentException.class, () -> service.rechercherOffres(vide, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> service.rechercherOffres(vide, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.rechercherOffres(vide, 0, 51));
    }
}
