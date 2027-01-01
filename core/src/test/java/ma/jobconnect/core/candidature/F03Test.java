package ma.jobconnect.core.candidature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import ma.jobconnect.core.entretien.AvisJury;
import ma.jobconnect.core.entretien.Creneau;
import ma.jobconnect.core.entretien.Evaluateur;
import ma.jobconnect.core.entretien.DecisionFinale;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.OffreStage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** F-03 : l'historique d'un candidat est trié du plus ancien au plus récent. */
@ExtendWith(MockitoExtension.class)
class F03Test {

    @Mock
    EntityManager em;

    @Mock
    TypedQuery<Candidature> qCandidatures;

    @Mock
    TypedQuery<Creneau> qCreneaux;

    @Mock
    TypedQuery<AvisJury> qAvis;

    @InjectMocks
    HistoriqueService service;

    @Test
    void historiqueTrieDuPlusAncienAuPlusRecent() {
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.PRO), "Stage", "Rabat", 3000, 6);

        Candidature candidature = mock(Candidature.class);
        when(candidature.getCreeLe()).thenReturn(LocalDateTime.of(2027, 2, 1, 9, 0));
        when(candidature.getOffre()).thenReturn(offre);
        when(candidature.getEtape()).thenReturn(PipelineEtape.ENTRETIEN);

        Creneau creneau = mock(Creneau.class);
        when(creneau.getDebut()).thenReturn(LocalDateTime.of(2027, 2, 3, 10, 0));
        when(creneau.isConfirme()).thenReturn(true);
        when(creneau.getEvaluateur()).thenReturn(new Evaluateur("Sara", "sara@jobconnect.ma"));

        AvisJury avis = mock(AvisJury.class);
        when(avis.getCreneau()).thenReturn(creneau);
        when(avis.getDecision()).thenReturn(DecisionFinale.FAVORABLE);

        when(em.createQuery(anyString(), eq(Candidature.class))).thenReturn(qCandidatures);
        when(em.createQuery(anyString(), eq(Creneau.class))).thenReturn(qCreneaux);
        when(em.createQuery(anyString(), eq(AvisJury.class))).thenReturn(qAvis);

        when(qCandidatures.setParameter(anyString(), any())).thenReturn(qCandidatures);
        when(qCandidatures.getResultList()).thenReturn(List.of(candidature));
        when(qCreneaux.setParameter(anyString(), any())).thenReturn(qCreneaux);
        when(qCreneaux.getResultList()).thenReturn(List.of(creneau));
        when(qAvis.setParameter(anyString(), any())).thenReturn(qAvis);
        when(qAvis.getResultList()).thenReturn(List.of(avis));

        List<HistoriqueService.Evenement> historique = service.historiquePourProfil(7L);

        assertEquals(3, historique.size());
        assertEquals("CANDIDATURE", historique.get(0).type());
        assertEquals("ENTRETIEN", historique.get(1).type());
        assertEquals("DECISION", historique.get(2).type());
        assertEquals(LocalDateTime.of(2027, 2, 1, 9, 0), historique.get(0).date());
    }
}
