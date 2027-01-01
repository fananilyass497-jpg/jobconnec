package ma.jobconnect.core.candidature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.offre.CritereObligatoire;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.OffreEmploi;
import ma.jobconnect.core.offre.TypeContrat;
import ma.jobconnect.core.offre.TypeCritere;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * RM-02 : une candidature qui ne respecte pas un critère obligatoire est bloquée,
 * sauf si le recruteur la force avec une justification, et l'entreprise est alertée.
 */
@ExtendWith(MockitoExtension.class)
class RM02Test {

    @Mock
    EntityManager em;

    @Mock
    AlerteService alertes;

    @InjectMocks
    CandidatureService service;

    private CandidatProfil profil(String diplome, int annees, boolean autorisation) {
        CandidatProfil p = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), 10000);
        p.definirQualifications(diplome, annees, autorisation);
        return p;
    }

    private Offre offreAvecCriteres(CritereObligatoire... criteres) {
        Entreprise entreprise = new Entreprise("Acme", Formule.PRO);
        Offre offre = new OffreEmploi(entreprise, "Dev Java", "Casablanca", TypeContrat.CDI, 15000, true);
        for (CritereObligatoire c : criteres) {
            offre.ajouterCritere(c);
        }
        return offre;
    }

    @Test
    void candidatureBloqueeSansForcage() {
        CandidatProfil p = profil("LICENCE", 1, true);
        Offre offre = offreAvecCriteres(new CritereObligatoire(TypeCritere.ANNEES_EXPERIENCE, "3"));
        when(em.find(CandidatProfil.class, 1L)).thenReturn(p);
        when(em.find(Offre.class, 2L)).thenReturn(offre);

        CandidatureBloqueeException e = assertThrows(CandidatureBloqueeException.class,
                () -> service.postuler(1L, 2L, false, null));

        assertEquals(java.util.List.of(TypeCritere.ANNEES_EXPERIENCE), e.getCriteresManquants());
        verify(em, never()).persist(any());
        verify(alertes, never()).alerterManager(anyString(), anyString());
    }

    @Test
    void forcageAvecJustificationCreeLaCandidatureEtAlerte() {
        CandidatProfil p = profil("LICENCE", 1, true);
        Offre offre = offreAvecCriteres(new CritereObligatoire(TypeCritere.ANNEES_EXPERIENCE, "3"));
        when(em.find(CandidatProfil.class, 1L)).thenReturn(p);
        when(em.find(Offre.class, 2L)).thenReturn(offre);

        Candidature c = service.postuler(1L, 2L, true, "Profil très prometteur, stage interne");

        assertEquals("Profil très prometteur, stage interne", c.getJustificationForcage());
        assertEquals(PipelineEtape.RECUE, c.getEtape());
        verify(em).persist(c);
        verify(alertes).alerterManager(anyString(), anyString());
    }

    @Test
    void forcageSansJustificationEstRefuse() {
        CandidatProfil p = profil("LICENCE", 1, true);
        Offre offre = offreAvecCriteres(new CritereObligatoire(TypeCritere.ANNEES_EXPERIENCE, "3"));
        when(em.find(CandidatProfil.class, 1L)).thenReturn(p);
        when(em.find(Offre.class, 2L)).thenReturn(offre);

        assertThrows(IllegalArgumentException.class, () -> service.postuler(1L, 2L, true, "  "));
        verify(em, never()).persist(any());
    }

    @Test
    void candidatureRecevableQuandTousLesCriteresSontRemplis() {
        CandidatProfil p = profil("MASTER", 4, true);
        Offre offre = offreAvecCriteres(
                new CritereObligatoire(TypeCritere.DIPLOME_MINIMAL, "LICENCE"),
                new CritereObligatoire(TypeCritere.ANNEES_EXPERIENCE, "3"),
                new CritereObligatoire(TypeCritere.AUTORISATION_TRAVAIL, "OUI"));
        when(em.find(CandidatProfil.class, 1L)).thenReturn(p);
        when(em.find(Offre.class, 2L)).thenReturn(offre);

        Candidature c = service.postuler(1L, 2L, false, null);

        assertEquals(PipelineEtape.RECUE, c.getEtape());
        verify(alertes, never()).alerterManager(anyString(), anyString());
    }

    @Test
    void evaluatorDetecteChaqueCritereNonRempli() {
        CandidatProfil p = profil("BAC", 0, false);
        Offre offre = offreAvecCriteres(
                new CritereObligatoire(TypeCritere.DIPLOME_MINIMAL, "LICENCE"),
                new CritereObligatoire(TypeCritere.ANNEES_EXPERIENCE, "2"),
                new CritereObligatoire(TypeCritere.AUTORISATION_TRAVAIL, "OUI"));

        assertEquals(3, CriteresEvaluator.manquants(p, offre).size());
        assertFalse(CriteresEvaluator.manquants(profil("LICENCE", 2, true), offre).size() > 0);
        assertTrue(CriteresEvaluator.manquants(profil("DOCTORAT", 5, true), offre).isEmpty());
    }

    @Test
    void autorisationNonExigeeNeBloquePas() {
        CandidatProfil p = profil("BAC", 0, false);
        Offre offre = offreAvecCriteres(new CritereObligatoire(TypeCritere.AUTORISATION_TRAVAIL, "NON"));

        assertTrue(CriteresEvaluator.manquants(p, offre).isEmpty());
    }
}
