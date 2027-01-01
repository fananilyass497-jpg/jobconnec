package ma.jobconnect.core.offre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * RM-06 : une entreprise ne peut pas avoir plus d'offres actives que la limite de sa formule.
 */
@ExtendWith(MockitoExtension.class)
class RM06Test {

    @Mock
    EntityManager em;

    @Mock
    TypedQuery<Long> requete;

    @InjectMocks
    OffreService service;

    private Offre offreBasic(Formule formule) {
        Entreprise entreprise = new Entreprise("Acme", formule);
        return new OffreEmploi(entreprise, "Dev Java", "Casablanca", TypeContrat.CDI, 15000, true);
    }

    private void compteOffresPubliees(long nombre) {
        when(em.createQuery(anyString(), eq(Long.class))).thenReturn(requete);
        when(requete.setParameter(anyString(), any())).thenReturn(requete);
        when(requete.getSingleResult()).thenReturn(nombre);
    }

    @Test
    void publicationRefuseeQuandLaLimiteEstAtteinte() {
        Offre offre = offreBasic(Formule.BASIC);
        when(em.find(Offre.class, 1L)).thenReturn(offre);
        compteOffresPubliees(Formule.BASIC.maxOffresActives());

        assertThrows(LimiteOffresDepasseeException.class, () -> service.publier(1L));
        assertEquals(StatutOffre.BROUILLON, offre.getStatut());
    }

    @Test
    void publicationAccepteeSousLaLimite() {
        Offre offre = offreBasic(Formule.PRO);
        when(em.find(Offre.class, 2L)).thenReturn(offre);
        compteOffresPubliees(Formule.PRO.maxOffresActives() - 1);

        service.publier(2L);

        assertEquals(StatutOffre.PUBLIEE, offre.getStatut());
        verify(requete).getSingleResult();
    }
}
