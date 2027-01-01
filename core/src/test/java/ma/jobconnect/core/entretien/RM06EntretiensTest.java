package ma.jobconnect.core.entretien;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.OffreStage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * RM-06 (entretiens) : un évaluateur ne peut pas faire plus de 6 entretiens par jour.
 * F-12 : un candidat ne peut pas avoir deux entretiens qui se chevauchent.
 */
@ExtendWith(MockitoExtension.class)
class RM06EntretiensTest {

    @Mock
    EntityManager em;

    @Mock
    TypedQuery<Long> requete;

    @InjectMocks
    CreneauService service;

    private final LocalDateTime debut = LocalDateTime.of(2027, 1, 12, 10, 0);

    private Creneau creneau() {
        Evaluateur ev = new Evaluateur("Sara", "sara@jobconnect.ma");
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.BASIC), "Stage", "Rabat", 3000, 6);
        return new Creneau(ev, offre, debut, debut.plusHours(1));
    }

    private Candidature candidature() {
        CandidatProfil p = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.BASIC), "Stage", "Rabat", 3000, 6);
        return new Candidature(p, offre, null);
    }

    @Test
    void septiemeEntretienDuJourEstRefuse() {
        Creneau c = creneau();
        when(em.find(Creneau.class, 1L)).thenReturn(c);
        when(em.find(Candidature.class, 2L)).thenReturn(candidature());
        when(em.createQuery(anyString(), eq(Long.class))).thenReturn(requete);
        when(requete.setParameter(anyString(), any())).thenReturn(requete);
        // 1er appel : pas de chevauchement du candidat ; 2e appel : 6 entretiens déjà prévus ce jour
        when(requete.getSingleResult()).thenReturn(0L, 6L);

        assertThrows(IllegalStateException.class, () -> service.reserver(1L, 2L, debut.minusDays(1)));
        verify(em, never()).flush();
    }
}
