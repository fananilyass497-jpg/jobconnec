package ma.jobconnect.core.embauche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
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

/** F-14 : la proposition d'embauche est un PDF, disponible seulement à l'étape PROPOSITION. */
@ExtendWith(MockitoExtension.class)
class F14Test {

    @Mock
    EntityManager em;

    @InjectMocks
    PropositionEmbaucheService service;

    private Candidature candidatureA(PipelineEtape etape) {
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.PRO), "Stage", "Rabat", 3000, 6);
        CandidatProfil profil = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        Candidature candidature = new Candidature(profil, offre, null);
        candidature.avancerVers(PipelineEtape.PRESELECTIONNEE);
        candidature.avancerVers(PipelineEtape.ENTRETIEN);
        if (etape == PipelineEtape.PROPOSITION) {
            candidature.avancerVers(PipelineEtape.PROPOSITION);
        }
        return candidature;
    }

    @Test
    void propositionEstUnPdfALetapeProposition() {
        when(em.find(Candidature.class, 5L)).thenReturn(candidatureA(PipelineEtape.PROPOSITION));

        byte[] pdf = service.generer(5L);

        assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII));
        assertTrue(pdf.length > 100);
    }

    @Test
    void propositionRefuseeAvantLetapeProposition() {
        when(em.find(Candidature.class, 6L)).thenReturn(candidatureA(PipelineEtape.ENTRETIEN));

        assertThrows(IllegalStateException.class, () -> service.generer(6L));
    }

    @Test
    void candidatureInconnueEstRefusee() {
        when(em.find(Candidature.class, 9L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.generer(9L));
    }
}
