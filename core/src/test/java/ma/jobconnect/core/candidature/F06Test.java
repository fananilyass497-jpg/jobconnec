package ma.jobconnect.core.candidature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.OffreStage;
import org.junit.jupiter.api.Test;

/** F-06 : pipeline de recrutement par offre, transitions contrôlées. */
class F06Test {

    private Candidature nouvelle() {
        CandidatProfil p = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        Offre o = new OffreStage(new Entreprise("Acme", Formule.BASIC), "Stage Java", "Rabat", 3000, 6);
        return new Candidature(p, o, null);
    }

    @Test
    void parcoursCompletJusquaLEmbauche() {
        Candidature c = nouvelle();
        c.avancerVers(PipelineEtape.PRESELECTIONNEE);
        c.avancerVers(PipelineEtape.TEST);
        c.avancerVers(PipelineEtape.ENTRETIEN);
        c.avancerVers(PipelineEtape.PROPOSITION);
        c.avancerVers(PipelineEtape.EMBAUCHE);

        assertEquals(PipelineEtape.EMBAUCHE, c.getEtape());
    }

    @Test
    void sautDEtapeEstInterdit() {
        Candidature c = nouvelle();

        assertThrows(IllegalStateException.class, () -> c.avancerVers(PipelineEtape.EMBAUCHE));
        assertEquals(PipelineEtape.RECUE, c.getEtape());
    }

    @Test
    void etatsFinauxNeChangentPlus() {
        Candidature c = nouvelle();
        c.avancerVers(PipelineEtape.REFUSEE);

        assertFalse(PipelineEtape.REFUSEE.peutAller(PipelineEtape.RECUE));
        assertThrows(IllegalStateException.class, () -> c.avancerVers(PipelineEtape.PRESELECTIONNEE));
    }

    @Test
    void refusPossibleDepuisChaqueEtapeActive() {
        assertTrue(PipelineEtape.RECUE.peutAller(PipelineEtape.REFUSEE));
        assertTrue(PipelineEtape.ENTRETIEN.peutAller(PipelineEtape.REFUSEE));
        assertTrue(PipelineEtape.PROPOSITION.peutAller(PipelineEtape.REFUSEE));
    }
}
