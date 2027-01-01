package ma.jobconnect.core.entretien;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.candidature.PipelineEtape;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.OffreStage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** F-13 : grille notée (0 à 5), avis du jury et décision finale appliquée au pipeline. */
@ExtendWith(MockitoExtension.class)
class F13Test {

    @Mock
    EntityManager em;

    @InjectMocks
    AvisService service;

    private final LocalDateTime debut = LocalDateTime.of(2027, 2, 3, 10, 0);

    /** Crée un créneau réservé par une candidature déjà à l'étape ENTRETIEN. */
    private Creneau creneauEnEntretien() {
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.PRO), "Stage", "Rabat", 3000, 6);
        Evaluateur ev = new Evaluateur("Sara", "sara@jobconnect.ma");
        Creneau creneau = new Creneau(ev, offre, debut, debut.plusHours(1));
        CandidatProfil profil = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        Candidature candidature = new Candidature(profil, offre, null);
        candidature.avancerVers(PipelineEtape.PRESELECTIONNEE);
        candidature.avancerVers(PipelineEtape.ENTRETIEN);
        creneau.reserver(candidature, debut.minusDays(2));
        return creneau;
    }

    private List<CritereNote> grilleValide() {
        return List.of(new CritereNote("Technique", 4), new CritereNote("Communication", 3));
    }

    @Test
    void noteHorsIntervalleEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new CritereNote("Technique", 6));
        assertThrows(IllegalArgumentException.class, () -> new CritereNote("Technique", -1));
    }

    @Test
    void grilleVideEstRefusee() {
        Creneau creneau = creneauEnEntretien();

        assertThrows(IllegalArgumentException.class,
                () -> new AvisJury(creneau, List.of(), DecisionFinale.FAVORABLE));
    }

    @Test
    void decisionFavorableFaitPasserEnProposition() {
        Creneau creneau = creneauEnEntretien();
        when(em.find(Creneau.class, 1L)).thenReturn(creneau);

        AvisJury avis = service.enregistrer(1L, grilleValide(), DecisionFinale.FAVORABLE);

        assertEquals(DecisionFinale.FAVORABLE, avis.getDecision());
        assertEquals(PipelineEtape.PROPOSITION, creneau.getCandidature().getEtape());
    }

    @Test
    void decisionDefavorableRefuseLaCandidature() {
        Creneau creneau = creneauEnEntretien();
        when(em.find(Creneau.class, 1L)).thenReturn(creneau);

        service.enregistrer(1L, grilleValide(), DecisionFinale.DEFAVORABLE);

        assertEquals(PipelineEtape.REFUSEE, creneau.getCandidature().getEtape());
    }

    @Test
    void aRevoirNeChangePasLEtape() {
        Creneau creneau = creneauEnEntretien();
        when(em.find(Creneau.class, 1L)).thenReturn(creneau);

        service.enregistrer(1L, grilleValide(), DecisionFinale.A_REVOIR);

        assertEquals(PipelineEtape.ENTRETIEN, creneau.getCandidature().getEtape());
    }
}
